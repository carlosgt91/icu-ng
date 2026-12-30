package com.carlosgt.atak.icung.plugin;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.media.MediaCodecInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.SurfaceView;
import android.view.WindowManager;

import com.atakmap.android.cot.CotMapComponent;
import com.atakmap.android.ipc.AtakBroadcast;
import com.atakmap.android.maps.MapView;
import com.atakmap.comms.ReportingRate;
import com.atakmap.coremap.cot.event.CotDetail;
import com.pedro.common.ConnectChecker;
import com.pedro.common.VideoCodec;
import com.pedro.encoder.input.sources.audio.MicrophoneSource;
import com.pedro.encoder.input.sources.video.Camera2Source;
import com.pedro.encoder.input.sources.video.VideoSource;
import com.pedro.encoder.input.video.CameraHelper;
import com.pedro.library.base.StreamBase;
import com.pedro.library.rtsp.RtspStream;
import com.pedro.library.srt.SrtStream;
import com.pedro.library.util.BitrateAdapter;
import com.pedro.library.util.streamclient.RtspStreamClient;
import com.pedro.library.util.streamclient.SrtStreamClient;
import com.pedro.rtsp.rtsp.klv.FrameTiming;

import java.security.cert.X509Certificate;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import gov.tak.api.video.ConnectionEntry;
import gov.tak.api.video.IVideoConnectionManager;

/**
 * Single owner of the camera/encoder/stream, independent of any UI. The
 * pane, the REC map button and the self-marker radial button are all just
 * views onto this - none of them owns the stream, so it can be started from
 * the map without the pane ever being opened, and closing the pane never
 * affects a running stream.
 *
 * Uses RootEncoder's StreamBase API (RtspStream/SrtStream) instead of the
 * older Camera2Base: StreamBase streams with or without a preview attached
 * and lets the video source be swapped (Camera2Source / UVC), which the
 * Camera2Base classes cannot.
 *
 * All listener callbacks are delivered on the main thread - RootEncoder's
 * ConnectChecker fires from its network threads.
 *
 * Screen off / app switch: the plugin runs inside ATAK, whose only
 * foreground service is of type "location", so Android revokes the camera
 * whenever ATAK leaves the foreground. While live the screen is kept on so
 * it never times out by itself; when ATAK comes back after the power button
 * or another app, the camera is reopened, and a connection the server
 * dropped meanwhile is re-established.
 *
 * With the ICU NG Capture app installed, the stream runs in that app
 * instead (see CaptureLink): its own camera foreground service keeps
 * streaming with the screen off. This class then drives it, keeps the
 * CoT/video bookkeeping, works out the KLV and hands the pane's preview
 * surface over. While idle the pane preview is still drawn here.
 */
public class StreamController implements ConnectChecker {

    private static final String TAG = "IcuNgStream";

    public enum State { IDLE, CONNECTING, STREAMING, ERROR }

    public interface Listener {
        /** @param message user-facing text for ERROR, null otherwise */
        void onStreamStateChanged(State state, String message);
    }

    private static final TrustManager TRUST_ALL_CERTS = new X509TrustManager() {
        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    };

    private static final int AUDIO_SAMPLE_RATE = 32000;
    private static final int AUDIO_BITRATE = 64 * 1024;

    private final Context atakContext;
    private final Context pluginContext;
    private final IVideoConnectionManager videoConnectionManager;
    private final SelfSensorFovController sensorFovController;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();

    private StreamBase stream;
    private boolean streamIsSrt;
    // Resolution and fps the stream's encoder was built with.
    private String streamEncoderKey;
    private MicrophoneSource microphone;
    // False when the stream started muted: no audio track was announced.
    private boolean audioAnnounced;
    private BitrateAdapter bitrateAdapter;
    private volatile boolean adaptiveBitrate;
    private boolean previewPaused;
    private SurfaceView previewSurface;
    private State state = State.IDLE;
    private String stateMessage;
    private ConnectionEntry connectionEntry;
    private StreamSettings activeSettings;
    private KlvTelemetry klvTelemetry;
    // The rotation the running stream's picture was laid out with (local
    // encoder or the Capture app), for the KLV frame corners.
    private int streamRotation;
    private boolean atakStopped;
    private boolean cameraLostInBackground;
    private boolean reconnectOnForeground;
    // Link to the ICU NG Capture app, made once it is seen installed.
    private CaptureLink captureLink;
    /** a stream is live in the Capture app */
    private boolean remoteLive;
    // Until the app first reports the new stream live, an IDLE from it is
    // its state from before this start, not the end of this stream.
    private boolean remoteConfirmed;
    // A status in flight when the user stops must not bring it back.
    private long ignoreRemoteUntil;
    // After a stop the app holds the camera until it reports IDLE; only
    // then can the idle pane preview open it here again.
    private boolean awaitingRemoteRelease;

    // A connection dropped with ATAK in front is retried until the user
    // stops: 2, 4, 8, 16 s, then every 30 s. The announcement, KLV and
    // preview stay up meanwhile, so viewers get the stream back by itself.
    private static final long RETRY_FIRST_MS = 2000;
    private static final long RETRY_MAX_MS = 30000;
    private boolean retrying;
    private int retryAttempt;
    private final Runnable retryConnect = this::reconnectNow;
    private final ServerVideoFeed serverFeed = new ServerVideoFeed();
    // Whether the running stream was listed on the TAK Server.
    private boolean feedListed;

    private static final long REMOTE_START_TIMEOUT_MS = 15000;
    private static final long REMOTE_RELEASE_TIMEOUT_MS = 3000;

    private final Runnable remoteStartTimeout = new Runnable() {
        @Override
        public void run() {
            if (!remoteLive || remoteConfirmed) return;
            Log.w(TAG, "ICU NG Capture no ha confirmado la emision");
            captureLink.stop();
            endRemote();
            setState(State.ERROR, pluginContext.getString(R.string.status_error_capture_app));
        }
    };

    private final Runnable remoteReleaseTimeout = new Runnable() {
        @Override
        public void run() {
            if (!awaitingRemoteRelease) return;
            awaitingRemoteRelease = false;
            reattachLocalPreview();
        }
    };

    public StreamController(Context atakContext, Context pluginContext,
            IVideoConnectionManager videoConnectionManager,
            SelfSensorFovController sensorFovController) {
        this.atakContext = atakContext;
        this.pluginContext = pluginContext;
        this.videoConnectionManager = videoConnectionManager;
        this.sensorFovController = sensorFovController;
        ((Application) atakContext.getApplicationContext())
                .registerActivityLifecycleCallbacks(lifecycle);
        usesCaptureApp();
    }

    /**
     * Whether streams go through the ICU NG Capture app. Looked up again
     * while it is not found: it may be installed while ATAK runs.
     */
    public boolean usesCaptureApp() {
        if (captureLink == null && CaptureLink.isInstalled(atakContext)) {
            Log.i(TAG, "ICU NG Capture instalada: la emision se hace desde ella");
            captureLink = new CaptureLink(atakContext, this::onCaptureState);
            captureLink.bind();
        }
        return captureLink != null;
    }

    public void addListener(Listener l) {
        listeners.add(l);
        l.onStreamStateChanged(state, stateMessage);
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    public State getState() {
        return state;
    }

    public boolean isStreaming() {
        return remoteLive || retrying || (stream != null && stream.isStreaming());
    }

    public ConnectionEntry getConnectionEntry() {
        return connectionEntry;
    }

    /** Settings of the stream currently running, or null when stopped. */
    public StreamSettings getActiveSettings() {
        return isStreaming() ? activeSettings : null;
    }

    /** Starts streaming with the persisted settings. Must be called on the main thread. */
    public void start() {
        if (isStreaming()) return;
        resumePreview();

        StreamSettings settings = StreamSettings.load(atakContext);
        Integer error = settings.validate();
        if (error != null) {
            setState(State.ERROR, error == R.string.status_error_scheme_format
                    ? pluginContext.getString(error, settings.expectedScheme())
                    : pluginContext.getString(error));
            return;
        }

        // The network source needs no camera, so the plugin streams it
        // itself even in the background: the Capture app is only for cameras.
        if (usesCaptureApp() && settings.camera != StreamSettings.CAMERA_NETWORK) {
            startRemote(settings);
            return;
        }

        try {
            startStream(settings);
        } catch (RuntimeException e) {
            // Whatever goes wrong inside the camera/GL/encoder stack, it must
            // end as an error on screen, never as an exception that takes
            // ATAK down with it.
            Log.e(TAG, "no se pudo iniciar la emision", e);
            failCamera();
        }
    }

    private void startStream(StreamSettings settings) {
        ensureStream(settings.protocol == StreamSettings.PROTOCOL_SRT, settings);
        // The preview may be reading an older source address: read the one
        // the stream starts with.
        if (settings.camera == StreamSettings.CAMERA_NETWORK) {
            stream.changeVideoSource(new NetworkRtspSource(atakContext, settings.sourceUrl));
        }
        applyLocalLiveOptions(settings);
        if (settings.protocol == StreamSettings.PROTOCOL_RTSPS) {
            RtspStreamClient rtsps = (RtspStreamClient) stream.getStreamClient();
            rtsps.addCertificates(settings.trustAllCerts ? TRUST_ALL_CERTS : null);
            // A valid chain is not enough: the certificate must be this server's.
            rtsps.setTlsHostVerification(!settings.trustAllCerts);
        } else if (settings.protocol == StreamSettings.PROTOCOL_SRT
                && !settings.srtPassphrase.isEmpty()) {
            // SrtClient.setPassphrase() throws on anything outside 10-79
            // chars, empty included - empty means "no encryption".
            ((SrtStreamClient) stream.getStreamClient()).setPassphrase(
                    settings.srtPassphrase, settings.srtEncryptionType());
        }

        activeSettings = settings;
        // Muted from the start: leave the audio track out.
        audioAnnounced = settings.microphone;
        if (settings.protocol == StreamSettings.PROTOCOL_SRT) {
            ((SrtStreamClient) stream.getStreamClient()).setOnlyVideo(!audioAnnounced);
        } else {
            ((RtspStreamClient) stream.getStreamClient()).setOnlyVideo(!audioAnnounced);
        }
        // Before startStream(): the RTSP client decides whether to announce
        // the KLV track when it connects, from whether a supplier is set.
        startKlv(settings.camera);
        // Read by the RTSP packetizers when they are built, on connect.
        FrameTiming.setFps(settings.fps());
        FrameTiming.setPrecisionTimeStamps(settings.klv
                && settings.protocol != StreamSettings.PROTOCOL_SRT);
        setState(State.CONNECTING, null);
        stream.startStream(settings.url);
        // No local recording here: RootEncoder's recorder needs a newer
        // kotlinx-coroutines than the one ATAK ships, which wins inside
        // ATAK's process - stopping it threw NoSuchMethodError and took ATAK
        // down (1.2.0). Recording is done by ICU NG Capture only.

        // Anunciar por CoT/IVideoConnectionManager:
        // Cuando se emite por RTSPS (TLS hacia puerto 8555), se anuncia como RTSP plano
        // (puerto 8554 de MediaMTX) para que los demas ATAK puedan reproducirlo directamente
        // con su visor nativo (que no soporta TLS).
        connectionEntry = buildConnectionEntry(settings);
        if (connectionEntry != null) {
            videoConnectionManager.addConnectionEntry(connectionEntry);
            publishCotDetail(connectionEntry);
            listOnServer(settings, connectionEntry);
        }
        sensorFovController.refresh(true, settings.camera);
    }

    private void startRemote(StreamSettings settings) {
        // The pane preview may be holding the camera the app is about to
        // open; the preview surface itself is kept, for the app to draw in.
        releaseLocalCamera();
        mainHandler.removeCallbacks(remoteReleaseTimeout);
        awaitingRemoteRelease = false;
        // The track is announced whatever the camera, so that switching
        // from USB to a phone camera mid-stream still gets KLV.
        boolean klvTrack = settings.klv;
        int rotation = CameraHelper.getCameraOrientation(atakContext);
        streamRotation = rotation;
        if (!captureLink.start(settings, klvTrack, rotation,
                Recordings.fileName(streamAlias(), System.currentTimeMillis()))) {
            setState(State.ERROR, pluginContext.getString(R.string.status_error_capture_app));
            return;
        }
        remoteConfirmed = false;
        mainHandler.postDelayed(remoteStartTimeout, REMOTE_START_TIMEOUT_MS);
        beginRemote(settings);
        setState(State.CONNECTING, null);
    }

    private void beginRemote(StreamSettings settings) {
        remoteLive = true;
        activeSettings = settings;
        connectionEntry = buildConnectionEntry(settings);
        if (connectionEntry != null) {
            videoConnectionManager.addConnectionEntry(connectionEntry);
            publishCotDetail(connectionEntry);
            listOnServer(settings, connectionEntry);
        }
        sensorFovController.refresh(true, settings.camera);
        startKlv(settings.camera);
        sendPreviewToApp();
    }

    private void endRemote() {
        mainHandler.removeCallbacks(remoteStartTimeout);
        remoteLive = false;
        stopKlv();
        if (connectionEntry != null) {
            videoConnectionManager.removeConnectionEntry(connectionEntry.getUID());
            unlistFromServer(connectionEntry);
            connectionEntry = null;
        }
        sensorFovController.refresh(false);
        clearCotDetail();
        activeSettings = null;
    }

    private void sendPreviewToApp() {
        SurfaceView v = previewSurface;
        if (v == null || !v.getHolder().getSurface().isValid()) return;
        captureLink.setPreview(v.getHolder().getSurface(), v.getWidth(), v.getHeight());
    }

    private void releaseLocalCamera() {
        if (stream == null) return;
        if (stream.isOnPreview()) stream.stopPreview();
        releaseStream();
    }

    // The idle preview, back here once the app has let go of the camera.
    private void reattachLocalPreview() {
        SurfaceView v = previewSurface;
        if (v == null || previewPaused || isStreaming() || awaitingRemoteRelease || stream != null
                || !v.getHolder().getSurface().isValid()) return;
        attachPreview(v);
    }

    // Status from the Capture app, on the main thread. camera is -1 when
    // the app has gone away.
    private void onCaptureState(State remoteState, String message, int camera) {
        boolean live = remoteState == State.CONNECTING || remoteState == State.STREAMING;
        if (live) {
            if (!remoteLive) {
                // Running without us knowing: ATAK (or the plugin) restarted
                // while the app kept streaming. Take it over.
                if (System.currentTimeMillis() < ignoreRemoteUntil
                        || (stream != null && stream.isStreaming())) return;
                Log.i(TAG, "ICU NG Capture ya estaba emitiendo, se retoma");
                StreamSettings s = StreamSettings.load(atakContext);
                if (camera >= 0) s.camera = camera;
                releaseLocalCamera();
                beginRemote(s);
            }
            remoteConfirmed = true;
            mainHandler.removeCallbacks(remoteStartTimeout);
            if (remoteState != state || !java.util.Objects.equals(message, stateMessage)) {
                setState(remoteState, message);
            }
            return;
        }
        if (remoteLive && !remoteConfirmed && remoteState == State.IDLE && camera >= 0) {
            return; // the app's state from before this start
        }
        if (awaitingRemoteRelease) {
            awaitingRemoteRelease = false;
            mainHandler.removeCallbacks(remoteReleaseTimeout);
        }
        if (remoteLive) {
            endRemote();
            setState(remoteState, message);
        } else if (remoteState == State.ERROR) {
            setState(State.ERROR, message);
        }
        reattachLocalPreview();
    }

    /** Manual stop. Must be called on the main thread. */
    public void stop() {
        if (remoteLive) {
            ignoreRemoteUntil = System.currentTimeMillis() + 2000;
            awaitingRemoteRelease = true;
            mainHandler.postDelayed(remoteReleaseTimeout, REMOTE_RELEASE_TIMEOUT_MS);
            captureLink.stop();
            endRemote();
            setState(State.IDLE, null);
            return;
        }
        reconnectOnForeground = false;
        stopStreamOnly();
        setState(State.IDLE, null);
    }

    static long retryDelayMs(int attempt) {
        long d = RETRY_FIRST_MS << Math.min(Math.max(attempt, 0), 4);
        return Math.min(d, RETRY_MAX_MS);
    }

    private void scheduleRetry() {
        if (stream != null && stream.isStreaming()) stream.stopStream();
        retrying = true;
        long delay = retryDelayMs(retryAttempt++);
        Log.i(TAG, "conexion perdida, reintento en " + delay / 1000 + " s");
        mainHandler.removeCallbacks(retryConnect);
        mainHandler.postDelayed(retryConnect, delay);
        setState(State.CONNECTING, pluginContext.getString(R.string.status_retrying));
    }

    private void cancelRetry() {
        mainHandler.removeCallbacks(retryConnect);
        retrying = false;
    }

    private void reconnectNow() {
        if (!retrying || stream == null || activeSettings == null) return;
        if (inBackground()) {
            // The camera is gone; picked up again when ATAK is back in front.
            cancelRetry();
            stopStreamOnly();
            reconnectOnForeground = true;
            return;
        }
        retrying = false;
        Log.i(TAG, "reintentando la conexion");
        try {
            stream.startStream(activeSettings.url);
        } catch (RuntimeException e) {
            Log.e(TAG, "reintento fallido", e);
            failCamera();
        }
    }

    public void toggle() {
        if (isStreaming()) stop();
        else start();
    }

    /**
     * Attaches the pane's preview. Builds the stream for the persisted
     * protocol if there is none yet, so the user sees the camera as soon as
     * the pane opens.
     */
    public void attachPreview(SurfaceView surfaceView) {
        previewPaused = false;
        if (remoteLive || awaitingRemoteRelease) {
            // The app owns the camera: it draws into this surface.
            previewSurface = surfaceView;
            if (remoteLive) sendPreviewToApp();
            return;
        }
        if (stream == null) {
            // Or ensureStream() would open the camera on it, only for the
            // lines below to close and open it again.
            previewSurface = null;
            StreamSettings s = StreamSettings.load(atakContext);
            ensureStream(s.protocol == StreamSettings.PROTOCOL_SRT, s);
        }
        previewSurface = surfaceView;
        try {
            if (stream.isOnPreview()) stream.stopPreview();
            stream.startPreview(surfaceView);
        } catch (RuntimeException e) {
            Log.e(TAG, "no se pudo iniciar la vista previa", e);
            previewSurface = null;
            failCamera();
        }
    }

    // Tears everything down after a camera/encoder failure and reports it.
    private void failCamera() {
        try {
            stopStreamOnly();
        } catch (RuntimeException ignored) {
            // already broken - only cleanup left
        }
        try {
            releaseStream();
        } catch (RuntimeException ignored) {
            stream = null;
        }
        setState(State.ERROR, pluginContext.getString(R.string.status_error_camera));
    }

    /**
     * Releases the camera while nothing is streaming, keeping the surface so
     * {@link #resumePreview()} can bring the image back.
     *
     * @return false if there was nothing to pause
     */
    public boolean pausePreview() {
        if (previewSurface == null || stream == null || isStreaming()
                || remoteLive || awaitingRemoteRelease) return false;
        releaseLocalCamera();
        previewPaused = true;
        return true;
    }

    boolean isPreviewPaused() {
        return previewPaused;
    }

    public void resumePreview() {
        if (previewPaused && previewSurface != null
                && previewSurface.getHolder().getSurface().isValid()) {
            attachPreview(previewSurface);
        }
    }

    /**
     * Detaches the pane's preview. If nothing is streaming, the camera is
     * released entirely - holding it open with no preview and no stream
     * would only drain battery and block other camera users.
     */
    public void detachPreview(SurfaceView surfaceView) {
        if (previewSurface != surfaceView) return;
        previewPaused = false;
        // Returns once the app no longer draws into it, so the surface may
        // then be destroyed.
        if (captureLink != null) captureLink.setPreview(null, 0, 0);
        if (stream == null) {
            previewSurface = null;
            return;
        }
        previewSurface = null;
        if (stream.isOnPreview()) stream.stopPreview();
        if (!stream.isStreaming()) releaseStream();
    }

    /**
     * Called when the user picks another protocol in the pane while idle:
     * RTSP and SRT need different StreamBase classes, so the preview is
     * moved onto a fresh instance of the right one.
     *
     * @return false if a stream is running (protocol cannot change then)
     */
    public boolean onProtocolChanged(int protocol) {
        boolean wantSrt = protocol == StreamSettings.PROTOCOL_SRT;
        if (stream == null || streamIsSrt == wantSrt) return true;
        if (stream.isStreaming()) return false;
        // carries the preview over to the new instance
        ensureStream(wantSrt, StreamSettings.load(atakContext));
        return true;
    }

    /**
     * Switches the video source (back / front / USB). Works mid-stream:
     * RootEncoder swaps the source under the running encoder, so viewers
     * see the new camera without the stream reconnecting.
     */
    public void setCamera(int camera) {
        if (remoteLive) {
            // The Capture app has cameras only; the network source starts
            // with the next stream, from the plugin.
            if (activeSettings == null || camera == StreamSettings.CAMERA_NETWORK) return;
            activeSettings.camera = camera;
            captureLink.setCamera(camera);
            startKlv(camera); // stops it for USB
            sensorFovController.refresh(true, camera);
            return;
        }
        if (stream == null) return; // picked up from the settings on next build
        try {
            stream.changeVideoSource(createVideoSource(camera));
        } catch (RuntimeException e) {
            Log.e(TAG, "error cambiando camara", e);
            failCamera();
            return;
        }
        if (isStreaming()) sensorFovController.refresh(true, camera);
        // The KLV track is already negotiated; just describe the new camera.
        if (isStreaming() && (activeSettings == null || activeSettings.klv)) startKlv(camera);
    }

    public void dispose() {
        clearCotDetail();
        ((Application) atakContext.getApplicationContext())
                .unregisterActivityLifecycleCallbacks(lifecycle);
        setKeepScreenOn(false);
        // A stream in the Capture app is left running: that is the point
        // of it. Its notification stops it.
        mainHandler.removeCallbacks(remoteStartTimeout);
        mainHandler.removeCallbacks(remoteReleaseTimeout);
        if (captureLink != null) captureLink.dispose();
        reconnectOnForeground = false;
        stopStreamOnly();
        releaseStream();
        serverFeed.dispose();
        listeners.clear();
    }

    /**
     * Bitrate, adaptive bitrate and microphone, applied to the running
     * stream (wherever it runs) and kept for the next one.
     */
    public void applyLiveOptions(StreamSettings s) {
        if (remoteLive) {
            captureLink.setLiveOptions(s.videoBitrate(), s.adaptiveBitrate, !s.microphone);
        } else if (stream != null && stream.isStreaming()) {
            if (s.microphone && !audioAnnounced) {
                // The audio track can only be added by connecting again.
                stopStreamOnly();
                startStream(s);
                return;
            }
            applyLocalLiveOptions(s);
        }
    }

    private void applyLocalLiveOptions(StreamSettings s) {
        if (stream == null) return;
        Log.i(TAG, "opciones: " + s.videoBitrate() / 1024 + " kbps, adaptativo "
                + s.adaptiveBitrate + ", microfono " + s.microphone);
        if (s.microphone) microphone.unMute();
        else microphone.mute();
        adaptiveBitrate = s.adaptiveBitrate;
        bitrateAdapter = new BitrateAdapter(bitrate -> {
            StreamBase st = stream;
            if (st != null) st.setVideoBitrateOnFly(bitrate);
        });
        bitrateAdapter.setMaxBitrate(s.videoBitrate());
        if (stream.isStreaming()) stream.setVideoBitrateOnFly(s.videoBitrate());
    }

    // RootEncoder's measured upload rate, about once a second, on its
    // network thread: the adapter lowers the encoder bitrate while the link
    // is congested and raises it back towards the chosen one.
    @Override
    public void onNewBitrate(long bitrate) {
        BitrateAdapter adapter = bitrateAdapter;
        StreamBase st = stream;
        if (!adaptiveBitrate || adapter == null || st == null) return;
        adapter.adaptBitrate(bitrate, st.getStreamClient().hasCongestion());
    }

    private void ensureStream(boolean srt, StreamSettings settings) {
        if (stream != null && streamIsSrt == srt
                && settings.encoderKey().equals(streamEncoderKey)) return;
        SurfaceView preview = previewSurface;
        if (stream != null) releaseStream();

        VideoSource videoSource = createVideoSource(settings.camera);
        // The plugin context, not ATAK's: RootEncoder's GL pipeline loads its
        // shaders from its own raw resources, which live in the plugin APK.
        // With ATAK's context they don't resolve, GL init fails silently and
        // every camera ends up with no surface to draw into.
        microphone = new MicrophoneSource();
        stream = srt
                ? new SrtStream(pluginContext, this, videoSource, microphone)
                : new RtspStream(pluginContext, this, videoSource, microphone);
        streamIsSrt = srt;
        streamEncoderKey = settings.encoderKey();
        if (settings.codec == StreamSettings.CODEC_H265) {
            stream.setVideoCodec(VideoCodec.H265);
        } else {
            stream.setVideoCodec(VideoCodec.H264);
        }
        int rotation = CameraHelper.getCameraOrientation(atakContext);
        streamRotation = rotation;
        prepareVideo(stream, settings.codec == StreamSettings.CODEC_H264, settings.videoWidth(),
                settings.videoHeight(), settings.videoBitrate(), settings.fps(), rotation);
        stream.prepareAudio(AUDIO_SAMPLE_RATE, true, AUDIO_BITRATE);

        if (preview != null) {
            previewSurface = preview;
            stream.startPreview(preview);
        }
    }

    /**
     * Prepares the video encoder for a constant frame rate in a profile
     * every TAK client decodes. Left to itself the phone's encoder picks
     * H.264 High; Main (which Android encoders produce without B-frames)
     * is what TAK clients play most reliably. If the encoder refuses Main
     * it keeps its own choice. H.265 stays on the encoder's default, Main.
     *
     * The camera drops frames now and then (low light, a busy GPU); the
     * GL pipeline then repeats the last picture instead, so the stream
     * never has a gap, and caps the rate at fps. Receivers see one frame
     * every 1/fps s - WinTAK fails on anything else.
     */
    static void prepareVideo(StreamBase stream, boolean h264, int width, int height,
            int bitrate, int fps, int rotation) {
        boolean prepared = h264 && stream.prepareVideo(width, height, bitrate, fps, 2, rotation,
                MediaCodecInfo.CodecProfileLevel.AVCProfileMain, avcLevel(height),
                width, height, bitrate);
        if (!prepared) stream.prepareVideo(width, height, bitrate, fps, 2, rotation);
        stream.getGlInterface().setForceRender(true, fps);
        stream.forceFpsLimit(true);
    }

    // Lowest H.264 level that holds the frame size at 30 fps.
    private static int avcLevel(int height) {
        if (height <= 480) return MediaCodecInfo.CodecProfileLevel.AVCLevel3;
        if (height <= 720) return MediaCodecInfo.CodecProfileLevel.AVCLevel31;
        return MediaCodecInfo.CodecProfileLevel.AVCLevel4;
    }

    private void startKlv(int camera) {
        stopKlv();
        StreamSettings s = activeSettings;
        // Never for a USB camera: its pointing is unknown, and
        // the phone's attitude would describe the wrong camera.
        if (s == null || !s.klv
                || camera == StreamSettings.CAMERA_USB
                || camera == StreamSettings.CAMERA_NETWORK) return;
        String[] cameras = pluginContext.getResources().getStringArray(R.array.camera_entries);
        klvTelemetry = new KlvTelemetry(atakContext, camera,
                pluginContext.getString(R.string.app_name) + " " + cameras[camera].toLowerCase(),
                streamRotation);
        klvTelemetry.setMarking(s.classification(), s.country, s.missionId);
        klvTelemetry.setPointingListener(sensorFovController);
        if (remoteLive) klvTelemetry.start(captureLink::sendKlv);
        else klvTelemetry.start();
    }

    /** KLV is wanted and running, but there is no position to put in it. */
    boolean isKlvWaitingForPosition() {
        return klvTelemetry != null && !klvTelemetry.hasPosition();
    }

    private void stopKlv() {
        if (klvTelemetry != null) {
            klvTelemetry.stop();
            klvTelemetry = null;
        }
    }

    private VideoSource createVideoSource(int camera) {
        if (camera == StreamSettings.CAMERA_USB) {
            return new UsbCameraSource();
        }
        if (camera == StreamSettings.CAMERA_NETWORK) {
            StreamSettings s = activeSettings != null ? activeSettings : StreamSettings.load(atakContext);
            return new NetworkRtspSource(atakContext, s.sourceUrl);
        }
        Camera2Source source = new Camera2Source(atakContext);
        // Not running yet, so this only flips which camera start() opens.
        if (camera == StreamSettings.CAMERA_FRONT) source.switchCamera();
        return source;
    }

    private void releaseStream() {
        if (stream == null) return;
        stream.release();
        stream = null;
    }

    // Everything that undoes start() - shared by the manual stop and by any
    // connection failure, so CoT/video bookkeeping never falls out of sync
    // with the actual stream state.
    private void stopStreamOnly() {
        cancelRetry();
        retryAttempt = 0;
        if (stream != null && stream.isStreaming()) {
            stream.stopStream();
        }
        if (connectionEntry != null) {
            videoConnectionManager.removeConnectionEntry(connectionEntry.getUID());
            unlistFromServer(connectionEntry);
            connectionEntry = null;
        }
        sensorFovController.refresh(false);
        clearCotDetail();
        activeSettings = null;
        stopKlv();
        // Nothing left to show the camera for.
        if (stream != null && previewSurface == null) releaseStream();
    }

    private String feedUid() {
        MapView mv = MapView.getMapView();
        return ServerVideoFeed.feedUid(mv == null ? "unknown" : mv.getSelfMarker().getUID());
    }

    private void listOnServer(StreamSettings settings, ConnectionEntry entry) {
        feedListed = settings.serverFeed;
        if (feedListed) serverFeed.publish(entry, feedUid(), true);
    }

    private void unlistFromServer(ConnectionEntry entry) {
        if (!feedListed) return;
        feedListed = false;
        serverFeed.publish(entry, feedUid(), false);
    }

    /**
     * The path to announce for an SRT streamid, without the publisher's
     * credentials: the announcement goes to the whole network. MediaMTX's
     * "publish:path:user:pass" and the standard "#!::r=path,u=user,s=pass".
     */
    static String announcedPath(String streamId) {
        String id;
        try {
            id = java.net.URLDecoder.decode(streamId, "UTF-8");
        } catch (java.io.UnsupportedEncodingException | IllegalArgumentException e) {
            id = streamId;
        }
        if (id.startsWith("#!::")) {
            for (String item : id.substring(4).split(",")) {
                if (item.startsWith("r=")) return item.substring(2);
            }
            return "";
        }
        if (!id.startsWith("publish:") && !id.startsWith("read:")) return id;
        String rest = id.substring(id.indexOf(':') + 1);
        int credentials = rest.indexOf(':');
        return credentials < 0 ? rest : rest.substring(0, credentials);
    }

    /** IPv4 multicast (first octet 224 to 239), without a name lookup. */
    static boolean isMulticast(String host) {
        return host != null && host.matches("(22[4-9]|23[0-9])(\\.\\d{1,3}){3}");
    }

    private ConnectionEntry buildConnectionEntry(StreamSettings settings) {
        return buildConnectionEntry(settings, pluginContext.getPackageName(), streamAlias());
    }

    static ConnectionEntry buildConnectionEntry(StreamSettings settings, String packageName, String alias) {
        java.net.URI uri;
        try {
            uri = new java.net.URI(settings.url);
        } catch (java.net.URISyntaxException | NullPointerException e) {
            return null;
        }

        boolean srt = settings.protocol == StreamSettings.PROTOCOL_SRT;
        boolean rtsps = settings.protocol == StreamSettings.PROTOCOL_RTSPS;
        ConnectionEntry.Protocol cotProtocol = srt
                ? ConnectionEntry.Protocol.SRT
                : ConnectionEntry.Protocol.RTSP;

        if ("udp".equals(uri.getScheme())) {
            // Only a multicast group is something other ATAKs can open.
            if (!isMulticast(uri.getHost()) || uri.getPort() <= 0) return null;
            return new ConnectionEntry.Builder()
                    .setUID(packageName + "." + System.currentTimeMillis())
                    .setAlias(alias)
                    .setAddress(uri.getHost())
                    .setPort(uri.getPort())
                    .setProtocol(ConnectionEntry.Protocol.UDP)
                    .setSource(ConnectionEntry.Source.EXTERNAL)
                    .build();
        }

        String path = null;
        if (uri.getRawQuery() != null) {
            for (String pair : uri.getRawQuery().split("&")) {
                int eq = pair.indexOf('=');
                String key = eq >= 0 ? pair.substring(0, eq) : pair;
                if ("streamid".equalsIgnoreCase(key) && eq >= 0) {
                    path = announcedPath(pair.substring(eq + 1));
                    break;
                }
            }
        }
        if (path == null || path.isEmpty()) {
            path = uri.getPath();
        }

        int port = uri.getPort();
        if (rtsps) {
            // MediaMTX escucha en 8555 para RTSPS (push TLS) y en 8554 para RTSP (reproduccion TCP).
            // El visor de ATAK solo soporta RTSP plano (sin TLS). Al emitir por RTSPS en 8555 (o
            // puerto por defecto), se anuncia RTSP en 8554 para que otros ATAK lo reproduzcan.
            if (port == 8555 || port <= 0) {
                port = 8554;
            }
        } else if (port <= 0) {
            port = cotProtocol.getDefaultPort();
        }

        String host = uri.getHost();
        ConnectionEntry.Builder builder = new ConnectionEntry.Builder()
                .setUID(packageName + "." + System.currentTimeMillis())
                .setAlias(alias)
                .setAddress(host != null ? host : "")
                .setPort(port)
                .setPath(path != null ? path : "")
                .setProtocol(cotProtocol)
                .setSource(ConnectionEntry.Source.EXTERNAL);
        if (cotProtocol == ConnectionEntry.Protocol.RTSP) {
            builder.setRtspReliable(1);
        }
        if (srt && !settings.srtPassphrase.isEmpty()) {
            builder.setPassphrase(settings.srtPassphrase);
        }
        return builder.build();
    }

    // El callsign del usuario en ATAK, para que en la lista de Video de los
    // demas se vea de quien es cada emision (antes era siempre "ICU NG" y
    // dos moviles emitiendo a la vez salian con el mismo nombre).
    private String streamAlias() {
        String callsign = MapView.getMapView().getDeviceCallsign();
        return callsign == null || callsign.isEmpty()
                ? pluginContext.getString(R.string.app_name) : callsign;
    }

    public static CotDetail createCotDetail(ConnectionEntry entry) {
        if (entry == null) return null;
        CotDetail videoDetail = new CotDetail("__video");
        String playbackUrl = SelfVideoDetailHandler.buildPlaybackUrl(entry);
        videoDetail.setAttribute("url", playbackUrl);
        if (entry.getUID() != null && !entry.getUID().isEmpty()) {
            videoDetail.setAttribute("uid", entry.getUID());
        }
        if (entry.getAlias() != null && !entry.getAlias().isEmpty()) {
            videoDetail.setAttribute("sensor", entry.getAlias());
        }

        CotDetail ceDetail = new CotDetail("ConnectionEntry");
        ceDetail.setAttribute("address", entry.getAddress() != null ? entry.getAddress() : "");
        ceDetail.setAttribute("port", String.valueOf(entry.getPort()));
        ceDetail.setAttribute("path", entry.getPath() != null ? entry.getPath() : "");
        String protoStr = entry.getProtocol() == ConnectionEntry.Protocol.SRT ? "srt"
                : entry.getProtocol() == ConnectionEntry.Protocol.UDP ? "udp" : "rtsp";
        ceDetail.setAttribute("protocol", protoStr);
        if (protoStr.equals("rtsp")) ceDetail.setAttribute("rtspReliable", "1");
        if (entry.getAlias() != null && !entry.getAlias().isEmpty()) {
            ceDetail.setAttribute("alias", entry.getAlias());
        }
        if (entry.getUID() != null && !entry.getUID().isEmpty()) {
            ceDetail.setAttribute("uid", entry.getUID());
        }
        videoDetail.addChild(ceDetail);
        return videoDetail;
    }

    private void publishCotDetail(ConnectionEntry entry) {
        CotDetail detail = createCotDetail(entry);
        if (detail == null) return;
        try {
            CotMapComponent cmc = CotMapComponent.getInstance();
            if (cmc != null) {
                cmc.addAdditionalDetail("__video", detail);
            }
            AtakBroadcast ab = AtakBroadcast.getInstance();
            // Without a fix this would only hurry a report at 0,0; ATAK reports
            // by itself when it gets one.
            if (ab != null && SelfPosition.isKnown(
                    MapView.getMapView().getSelfMarker().getPoint())) {
                ab.sendBroadcast(new Intent(ReportingRate.REPORT_LOCATION)
                        .putExtra("reason", "ICU NG streaming started"));
            }
        } catch (Exception | LinkageError e) {
            Log.w(TAG, "no se pudo registrar __video en CotMapComponent", e);
        }
    }

    private void clearCotDetail() {
        try {
            CotMapComponent cmc = CotMapComponent.getInstance();
            if (cmc != null) {
                cmc.removeAdditionalDetail("__video");
            }
            AtakBroadcast ab = AtakBroadcast.getInstance();
            if (ab != null) {
                ab.sendBroadcast(new Intent(ReportingRate.REPORT_LOCATION)
                        .putExtra("reason", "ICU NG streaming stopped"));
            }
        } catch (Exception | LinkageError e) {
            Log.w(TAG, "no se pudo retirar __video de CotMapComponent", e);
        }
    }

    private void setState(State newState, String message) {
        state = newState;
        stateMessage = message;
        // Not needed when the Capture app streams: it keeps going with the
        // screen off.
        setKeepScreenOn(!remoteLive
                && (newState == State.CONNECTING || newState == State.STREAMING));
        for (Listener l : listeners) {
            l.onStreamStateChanged(newState, message);
        }
    }

    private void setKeepScreenOn(boolean on) {
        Context c = MapView.getMapView() == null ? null : MapView.getMapView().getContext();
        if (!(c instanceof Activity)) return;
        if (on) {
            ((Activity) c).getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            ((Activity) c).getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }

    private boolean inBackground() {
        return atakStopped;
    }

    // ATAK's map activity - the one whose leaving the screen takes the camera.
    private static boolean isMapActivity(Activity activity) {
        return MapView.getMapView() != null && MapView.getMapView().getContext() == activity;
    }

    // A connection lost while ATAK is in the background is not reported as
    // an error: the camera is gone anyway, so it is re-established as soon
    // as ATAK is back in front ("Conectando..." meanwhile).
    private void onLostConnection(State reportedState, String message) {
        // The disconnect RootEncoder reports for the stop before a retry.
        if (retrying) return;
        if (!inBackground() && activeSettings != null && stream != null) {
            scheduleRetry();
            return;
        }
        stopStreamOnly();
        if (inBackground()) {
            Log.i(TAG, "conexion perdida en segundo plano, se reconecta al volver");
            reconnectOnForeground = true;
            setState(State.CONNECTING, null);
        } else {
            setState(reportedState, message);
        }
    }

    private final Application.ActivityLifecycleCallbacks lifecycle =
            new Application.ActivityLifecycleCallbacks() {
        @Override
        public void onActivityStarted(Activity activity) {
            if (isMapActivity(activity)) atakStopped = false;
        }

        @Override
        public void onActivityStopped(Activity activity) {
            if (!isMapActivity(activity)) return;
            atakStopped = true;
            if (stream != null && (stream.isStreaming() || retrying)) {
                cameraLostInBackground = true;
            }
        }

        @Override
        public void onActivityResumed(Activity activity) {
            if (!isMapActivity(activity)) return;
            if (reconnectOnForeground) {
                reconnectOnForeground = false;
                cameraLostInBackground = false;
                Log.i(TAG, "ATAK en primer plano: reconectando");
                start();
            } else if (cameraLostInBackground) {
                cameraLostInBackground = false;
                reopenCamera();
            }
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    };

    // Android closed the phone camera while ATAK was in the background; the
    // encoder is still running, so a fresh source brings the picture back
    // without the viewers' stream reconnecting. A USB camera is not affected
    // (UVC goes through USB host, not the camera service).
    private void reopenCamera() {
        if (!isStreaming() || activeSettings == null
                || activeSettings.camera == StreamSettings.CAMERA_USB
                || activeSettings.camera == StreamSettings.CAMERA_NETWORK) return;
        Log.i(TAG, "ATAK en primer plano: reabriendo la camara");
        try {
            stream.changeVideoSource(createVideoSource(activeSettings.camera));
        } catch (RuntimeException e) {
            Log.e(TAG, "no se pudo reabrir la camara", e);
            failCamera();
        }
    }

    private void onMain(Runnable r) {
        if (Looper.myLooper() == Looper.getMainLooper()) r.run();
        else mainHandler.post(r);
    }

    // Callbacks from the RootEncoder connection that is currently streaming
    // are the only ones that can change state: once stop() has run, a late
    // onDisconnect() from the cleanup of that stream (verified in logcat to
    // arrive shortly after stopStream()) must not overwrite the error or
    // idle state the user is looking at.

    @Override
    public void onConnectionStarted(String url) {
        onMain(() -> {
            if (isStreaming()) setState(State.CONNECTING, null);
        });
    }

    @Override
    public void onConnectionSuccess() {
        onMain(() -> {
            retryAttempt = 0;
            if (isStreaming()) setState(State.STREAMING, null);
        });
    }

    @Override
    public void onConnectionFailed(String reason) {
        Log.w(TAG, "Conexion fallida (detalle interno de RootEncoder): " + reason);
        onMain(() -> {
            if (!isStreaming()) return;
            onLostConnection(State.ERROR, pluginContext.getString(R.string.status_error_connection));
        });
    }

    @Override
    public void onDisconnect() {
        onMain(() -> {
            if (!isStreaming()) return;
            onLostConnection(State.IDLE, null);
        });
    }

    @Override
    public void onAuthError() {
        Log.w(TAG, "Fallo de autenticacion reportado por RootEncoder");
        onMain(() -> {
            if (!isStreaming()) return;
            boolean missing = activeSettings != null
                    && !StreamSettings.urlHasCredentials(activeSettings.url);
            stopStreamOnly();
            setState(State.ERROR, pluginContext.getString(missing
                    ? R.string.status_error_auth_missing : R.string.status_error_auth));
        });
    }

    @Override
    public void onAuthSuccess() {
        onMain(() -> {
            if (isStreaming()) setState(State.STREAMING, null);
        });
    }
}
