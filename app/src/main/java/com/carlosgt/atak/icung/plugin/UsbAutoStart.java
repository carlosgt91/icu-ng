package com.carlosgt.atak.icung.plugin;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.preference.PreferenceManager;
import android.util.Log;

/**
 * Starts streaming when a USB camera is plugged in, if the operator turned
 * it on in Tool Preferences (off by default: nothing goes on air unasked).
 * A stream already running is left as it is.
 */
final class UsbAutoStart extends BroadcastReceiver {

    static final String KEY = "icung.usb_autostart";
    private static final String TAG = "IcuNgUsbAutoStart";

    private final Context atakContext;
    private final StreamController controller;

    UsbAutoStart(Context atakContext, StreamController controller) {
        this.atakContext = atakContext;
        this.controller = controller;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(intent.getAction())) return;
        UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
        if (!isCamera(device) || controller.isStreaming()
                || !PreferenceManager.getDefaultSharedPreferences(atakContext)
                        .getBoolean(KEY, false)) return;
        Log.i(TAG, "camara USB conectada: se empieza a emitir");
        StreamSettings s = StreamSettings.load(atakContext);
        s.camera = StreamSettings.CAMERA_USB;
        s.save(atakContext);
        controller.setCamera(StreamSettings.CAMERA_USB); // the preview may be on another
        controller.start();
    }

    private static boolean isCamera(UsbDevice device) {
        if (device == null) return false;
        for (int i = 0; i < device.getInterfaceCount(); i++) {
            if (device.getInterface(i).getInterfaceClass() == UsbConstants.USB_CLASS_VIDEO) {
                return true;
            }
        }
        return false;
    }
}
