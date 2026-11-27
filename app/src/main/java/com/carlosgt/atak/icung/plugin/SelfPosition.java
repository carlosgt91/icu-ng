package com.carlosgt.atak.icung.plugin;

import com.atakmap.coremap.maps.coords.GeoPoint;

/**
 * Whether ATAK's self marker says where the phone is. ATAK creates it at
 * GeoPoint.ZERO_POINT and leaves it there until the first fix or a manually
 * set location, and GeoPoint.isValid() accepts 0,0.
 */
final class SelfPosition {

    private SelfPosition() {
    }

    static boolean isKnown(GeoPoint p) {
        return p != null && isKnown(p.getLatitude(), p.getLongitude());
    }

    static boolean isKnown(double lat, double lon) {
        if (lat == 0 && lon == 0) return false;
        return lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180;
    }
}
