package com.carlosgt.atak.icung.plugin;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Surface;

import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.rtsp.RtspMediaSource;

import com.pedro.encoder.input.sources.OrientationConfig;
import com.pedro.encoder.input.sources.OrientationForced;
import com.pedro.encoder.input.sources.video.VideoSource;

/**
 * RootEncoder video source fed by another device's RTSP stream over the
 * network - e.g. the WiFi live view of HDZero goggles
 * (rtsp://&lt;goggles&gt;:8554/hdzero). The stream is decoded onto the
 * encoder's surface and encoded again, so everything ICU NG does with a
 * camera (RTSP/RTSPS/SRT out, the video on the self marker, the server
 * feed) works unchanged.
 *
 * The source needs no camera, so it keeps running with ATAK in the
 * background. If the remote stream is not there yet or drops, it retries
 * every few seconds; the outgoing stream repeats the last picture meanwhile.
 *
 * Simplest network setup: the remote device joins the phone's own hotspot,
 * so the phone reaches it locally and still uses mobile data for the server.
 */
public class NetworkRtspSource extends VideoSource {

    private static final String TAG = "IcuNgNetSource";
    private static final long RETRY_MS = 3000;
    private static final int TIMEOUT_MS = 8000;

    private final Context context;
    private final String sourceUrl;
    private final Handler main = new Handler(Looper.getMainLooper());

    private ExoPlayer player;
    private Surface surface;
    private boolean running;

    public NetworkRtspSource(Context context, String sourceUrl) {
        this.context = context.getApplicationContext();
        this.sourceUrl = sourceUrl;
    }

    @Override
    protected boolean create(int width, int height, int fps, int rotation) {
        // The remote stream has its own size; the GL pipeline scales it to
        // the encoder size. A missing address is not fatal: the preview
        // stays black until one is typed (the pane then builds a new source).
        return true;
    }

    @Override
    public void start(SurfaceTexture surfaceTexture) {
        setSurfaceTexture(surfaceTexture);
        if (running) return;
        surfaceTexture.setDefaultBufferSize(getWidth(), getHeight());
        surface = new Surface(surfaceTexture);
        running = true;
        runOnMain(this::openPlayer);
    }

    @Override
    public void stop() {
        running = false;
        runOnMain(this::closePlayer);
    }

    @Override
    public void release() {
        // nothing beyond stop()
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public OrientationConfig getOrientationConfig() {
        // A remote picture has no relation to how the phone is held.
        return new OrientationConfig(null, null, OrientationForced.LANDSCAPE);
    }

    private void openPlayer() {
        if (!running || player != null || surface == null) return;
        if (!StreamSettings.isRtspUrl(sourceUrl)) {
            Log.w(TAG, "sin direccion rtsp:// valida, no se abre: " + redact(sourceUrl));
            return;
        }
        Log.i(TAG, "abriendo " + redact(sourceUrl));
        // Small buffers: this is a live view, late frames are worth nothing.
        DefaultLoadControl loadControl = new DefaultLoadControl.Builder()
                .setBufferDurationsMs(200, 1000, 100, 100)
                .build();
        player = new ExoPlayer.Builder(context)
                .setLoadControl(loadControl)
                .build();
        player.setVolume(0f); // the operator's microphone is the audio track
        player.setVideoSurface(surface);
        player.setVideoScalingMode(C.VIDEO_SCALING_MODE_SCALE_TO_FIT);
        player.addListener(new Player.Listener() {
            @Override
            public void onPlayerError(PlaybackException error) {
                Log.w(TAG, "fuente de red caida (" + error.getErrorCodeName()
                        + "), reintento en " + RETRY_MS + " ms");
                closePlayer();
                main.postDelayed(NetworkRtspSource.this::openPlayer, RETRY_MS);
            }

            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_READY) Log.i(TAG, "fuente de red recibiendo");
                if (state == Player.STATE_ENDED) {
                    closePlayer();
                    main.postDelayed(NetworkRtspSource.this::openPlayer, RETRY_MS);
                }
            }
        });
        player.setMediaSource(new RtspMediaSource.Factory()
                .setTimeoutMs(TIMEOUT_MS)
                .createMediaSource(MediaItem.fromUri(Uri.parse(sourceUrl))));
        player.setPlayWhenReady(true);
        player.prepare();
    }

    private void closePlayer() {
        main.removeCallbacksAndMessages(null);
        if (player != null) {
            player.clearVideoSurface();
            player.release();
            player = null;
        }
        if (!running && surface != null) {
            surface.release();
            surface = null;
        }
    }

    private void runOnMain(Runnable r) {
        if (Looper.myLooper() == Looper.getMainLooper()) r.run();
        else main.post(r);
    }

    /** The URL for the log, without any user:password. */
    static String redact(String url) {
        if (url == null) return "";
        return url.replaceFirst("://[^/@]*@", "://***@");
    }
}
