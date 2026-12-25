package com.carlosgt.atak.icung.plugin;

import android.os.SystemClock;

import com.atakmap.android.cot.CotMapComponent;
import com.atakmap.android.cot.detail.SensorDetailHandler;
import com.atakmap.android.maps.MapView;
import com.atakmap.android.maps.Marker;
import com.atakmap.android.maps.PointMapItem;
import com.atakmap.android.maps.SensorFOV;
import com.atakmap.coremap.cot.event.CotDetail;
import com.atakmap.coremap.log.Log;

/**
 * Owns the <sensor> FOV cone on ICU NG's own self marker while streaming.
 * ATAK builds its own SA (CotMapComponent.getSelfEvent) without the detail
 * handlers, so SensorDetailHandler never writes <sensor> into it (checked in
 * the 5.8.0.7 main.jar bytecode; field test 30-11: the cone showed on the
 * streaming phone only). The cone is drawn locally with addFovToMap and the
 * <sensor> detail is published as an additional detail of the self report,
 * the same way as __video, so other clients draw it too.
 *
 * The cone follows the camera (azimuth true, lens field of view, ground
 * distance to the frame center) from {@link KlvTelemetry}. Without KLV
 * pointing (SRT, USB camera, KLV off, no attitude sensor) it falls back to
 * the direction of travel with a default width and range.
 *
 * Parameter order for addFovToMap is (azimuth, fov, range) - verified
 * against the SDK's own bytecode (LocalVariableTable), not assumed: the
 * obvious-looking (fov, azimuth, range) reading of the plan draft was wrong.
 */
public class SelfSensorFovController implements PointMapItem.OnPointChangedListener,
        KlvTelemetry.PointingListener {

    private static final double FOV_DEGREES = 60d;
    // Shortest cone drawn, so a camera pointing at its own feet still shows.
    private static final double MIN_RANGE_METERS = 10d;
    // Camera pointing older than this (two missed KLV ticks) is not trusted.
    private static final long POINTING_MAX_AGE_MS = 2500;
    private static final float[] COLOR = { 0f, 1f, 1f, 0.4f }; // r, g, b, alpha
    private static final String TAG = "IcuNgSensorFov";
    private static final String SENSOR_DETAIL = "sensor";

    private final Marker selfMarker;
    private boolean streaming;
    private boolean frontCamera;
    /**
     * Cone length without camera pointing, or with the camera at or above the
     * horizon, where its axis meets no ground (icung.fov_range_m). 200 m filled a
     * squad-scale map for a phone in hand or a body camera. With pointing the
     * cone keeps the real distance to the frame centre: it is also what the
     * <sensor> detail tells the rest of the network.
     */
    private double fallbackRange = StreamSettings.DEFAULT_FOV_RANGE_M;
    private SensorFOV fov;
    /** A <sensor> has gone out: the receivers have a cone to take down. */
    private boolean published;

    private double pointingAzimuth = Double.NaN;
    private double pointingFov;
    private double pointingRange;
    private long pointingTime;

    public SelfSensorFovController() {
        this.selfMarker = MapView.getMapView().getSelfMarker();
    }

    public void start() {
        selfMarker.addOnPointChangedListener(this);
    }

    public void stop() {
        selfMarker.removeOnPointChangedListener(this);
        removeFov();
        clearSensorDetail();
        published = false;
    }

    public void refresh(boolean streaming) {
        this.streaming = streaming;
        if (!streaming) pointingAzimuth = Double.NaN;
        update();
    }

    /** The front camera looks back from where the phone faces: the cone turns 180 degrees. */
    public void refresh(boolean streaming, int camera) {
        this.frontCamera = camera == StreamSettings.CAMERA_FRONT;
        final MapView mapView = MapView.getMapView();
        if (streaming && mapView != null) {
            fallbackRange = StreamSettings.load(mapView.getContext()).fovRangeM;
        }
        refresh(streaming);
    }

    @Override
    public void onPointChanged(PointMapItem item) {
        update();
    }

    @Override
    public void onPointing(double azimuthTrueDeg, double hfovDeg, double groundRangeM) {
        pointingAzimuth = azimuthTrueDeg;
        pointingFov = hfovDeg;
        pointingRange = Double.isNaN(groundRangeM) ? Double.NaN
                : Math.max(MIN_RANGE_METERS, groundRangeM);
        pointingTime = SystemClock.elapsedRealtime();
        update();
    }

    private void update() {
        if (!streaming || !SelfPosition.isKnown(selfMarker.getPoint())) {
            removeFov();
            return;
        }
        double azimuth;
        double width;
        double range;
        if (!Double.isNaN(pointingAzimuth)
                && SystemClock.elapsedRealtime() - pointingTime <= POINTING_MAX_AGE_MS) {
            azimuth = pointingAzimuth;
            width = pointingFov;
            // Camera level or looking up: real direction, fallback length.
            range = Double.isNaN(pointingRange) ? fallbackRange : pointingRange;
        } else {
            azimuth = selfMarker.getTrackHeading();
            // Standing still: no heading, and NaN would go out in the <sensor> detail.
            if (Double.isNaN(azimuth)) {
                removeFov();
                return;
            }
            if (frontCamera) azimuth += 180d;
            width = FOV_DEGREES;
            range = fallbackRange;
        }
        azimuth = ((azimuth % 360d) + 360d) % 360d;
        selfMarker.setMetaBoolean(SensorDetailHandler.SENSOR_FOV, true);
        fov = SensorDetailHandler.addFovToMap(selfMarker, azimuth, width, range, COLOR, true);
        publishSensorDetail(azimuth, width, range);
    }

    /** <sensor> in the self report, in the CoT sensor schema (azimuth true, fov edge to edge, range m). */
    private void publishSensorDetail(double azimuth, double width, double range) {
        CotDetail sensor = new CotDetail(SENSOR_DETAIL);
        sensor.setAttribute(SensorDetailHandler.AZIMUTH_ATTRIBUTE,
                String.valueOf((int) Math.round(azimuth) % 360));
        sensor.setAttribute(SensorDetailHandler.FOV_ATTRIBUTE,
                String.valueOf((int) Math.round(width)));
        sensor.setAttribute(SensorDetailHandler.RANGE_ATTRIBUTE,
                String.valueOf((int) Math.round(range)));
        sensor.setAttribute(SensorDetailHandler.FOV_RED, String.valueOf(COLOR[0]));
        sensor.setAttribute(SensorDetailHandler.FOV_GREEN, String.valueOf(COLOR[1]));
        sensor.setAttribute(SensorDetailHandler.FOV_BLUE, String.valueOf(COLOR[2]));
        sensor.setAttribute(SensorDetailHandler.FOV_ALPHA, String.valueOf(COLOR[3]));
        try {
            CotMapComponent cmc = CotMapComponent.getInstance();
            if (cmc != null) {
                cmc.addAdditionalDetail(SENSOR_DETAIL, sensor);
                published = true;
            }
        } catch (Exception | LinkageError e) {
            Log.w(TAG, "could not publish <sensor> in the self report", e);
        }
    }

    private void publishHiddenSensor() {
        CotDetail sensor = new CotDetail(SENSOR_DETAIL);
        sensor.setAttribute(SensorDetailHandler.AZIMUTH_ATTRIBUTE, "0");
        sensor.setAttribute(SensorDetailHandler.FOV_ATTRIBUTE, "1");
        sensor.setAttribute(SensorDetailHandler.RANGE_ATTRIBUTE, "1");
        sensor.setAttribute(SensorDetailHandler.FOV_ALPHA, "0.0");
        try {
            CotMapComponent cmc = CotMapComponent.getInstance();
            if (cmc != null) cmc.addAdditionalDetail(SENSOR_DETAIL, sensor);
        } catch (Exception | LinkageError e) {
            Log.w(TAG, "could not hide <sensor> in the self report", e);
        }
    }

    private void clearSensorDetail() {
        try {
            CotMapComponent cmc = CotMapComponent.getInstance();
            if (cmc != null) cmc.removeAdditionalDetail(SENSOR_DETAIL);
        } catch (Exception | LinkageError e) {
            Log.w(TAG, "could not remove <sensor> from the self report", e);
        }
    }

    private void removeFov() {
        selfMarker.removeMetaData(SensorDetailHandler.SENSOR_FOV);
        // A receiver keeps the last cone it was told about when <sensor> just stops
        // coming: an invisible one is what takes it off their map.
        if (published) publishHiddenSensor();
        if (fov != null) {
            fov.removeFromGroup();
            fov = null;
        }
    }
}
