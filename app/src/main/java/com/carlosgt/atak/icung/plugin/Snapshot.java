package com.carlosgt.atak.icung.plugin;

import android.graphics.Bitmap;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.PixelCopy;
import android.view.SurfaceView;

import androidx.annotation.RequiresApi;

import com.atakmap.android.maps.MapView;
import com.atakmap.android.user.PlacePointTool;
import com.atakmap.android.util.AttachmentManager;
import com.atakmap.coremap.log.Log;
import com.atakmap.coremap.maps.coords.GeoPointMetaData;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/**
 * Geotagged snapshot: the frame on screen becomes a marker where the phone is,
 * with the picture attached, so ATAK's own send shares both.
 *
 * <p>The frame is read back from the preview surface, so it works whether the
 * plugin or the Capture app is drawing there, at the preview's resolution.
 */
final class Snapshot {

    enum Result { DONE, NO_POSITION, NO_FRAME }

    interface Callback {
        void onSnapshot(Result result, String name);
    }

    private static final String TAG = "IcuNgSnapshot";
    /** The type ATAK gives its own quick pictures. */
    private static final String TYPE = "b-i-x-i";
    private static final int JPEG_QUALITY = 90;

    private Snapshot() {
    }

    /** Main thread; the callback comes back on it too. */
    @RequiresApi(Build.VERSION_CODES.N)
    static void take(SurfaceView preview, String namePrefix, Callback callback) {
        // Position and time are those of the tap, not of when the file is ready.
        final GeoPointMetaData where = MapView.getMapView().getSelfMarker().getGeoPointMetaData();
        if (!SelfPosition.isKnown(where.get())) {
            callback.onSnapshot(Result.NO_POSITION, null);
            return;
        }
        if (preview.getWidth() <= 0 || preview.getHeight() <= 0
                || !preview.getHolder().getSurface().isValid()) {
            callback.onSnapshot(Result.NO_FRAME, null);
            return;
        }
        final Date when = new Date();
        final Handler main = new Handler(Looper.getMainLooper());
        final Bitmap frame = Bitmap.createBitmap(preview.getWidth(), preview.getHeight(),
                Bitmap.Config.ARGB_8888);
        PixelCopy.request(preview, frame, copied -> {
            if (copied != PixelCopy.SUCCESS) {
                Log.w(TAG, "PixelCopy failed: " + copied);
                frame.recycle();
                callback.onSnapshot(Result.NO_FRAME, null);
                return;
            }
            new Thread(() -> save(frame, where, when, namePrefix, main, callback),
                    "icung-snapshot").start();
        }, main);
    }

    private static void save(Bitmap frame, GeoPointMetaData where, Date when, String namePrefix,
            Handler main, Callback callback) {
        final String uid = UUID.randomUUID().toString();
        final File file = new File(AttachmentManager.getFolderPath(uid, true),
                "ICUNG_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(when) + ".jpg");
        boolean written;
        try (OutputStream out = new FileOutputStream(file)) {
            written = frame.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
        } catch (IOException e) {
            Log.e(TAG, "cannot write the snapshot", e);
            written = false;
        }
        frame.recycle();
        final boolean ok = written;
        main.post(() -> {
            if (!ok) {
                callback.onSnapshot(Result.NO_FRAME, null);
                return;
            }
            final String name = namePrefix + " "
                    + new SimpleDateFormat("HH:mm:ss", Locale.US).format(when);
            new PlacePointTool.MarkerCreator(where)
                    .setUid(uid)
                    .setType(TYPE)
                    .setHow("h-g-i-g-o")
                    .setCallsign(name)
                    .setArchive(true)
                    .showCotDetails(false)
                    .setShowNewRadial(false)
                    .placePoint();
            AttachmentManager.notifyAttachmentChange(uid);
            callback.onSnapshot(Result.DONE, name);
        });
    }
}
