package com.carlosgt.atak.icung.plugin;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SelfPositionTest {
    @Test
    public void atakSelfMarkerBeforeAnyFixIsNotAPosition() {
        // ATAK creates the self marker at GeoPoint.ZERO_POINT, which isValid().
        assertFalse(SelfPosition.isKnown(0, 0));
    }

    @Test
    public void equatorAndGreenwichArePositions() {
        assertTrue(SelfPosition.isKnown(0, 9.5));
        assertTrue(SelfPosition.isKnown(39.5, 0));
        assertTrue(SelfPosition.isKnown(40.4, -3.7));
    }

    @Test
    public void missingOrOutOfRangeIsNotAPosition() {
        assertFalse(SelfPosition.isKnown(Double.NaN, -3.7));
        assertFalse(SelfPosition.isKnown(40.4, Double.NaN));
        assertFalse(SelfPosition.isKnown(91, 0));
        assertFalse(SelfPosition.isKnown(0, 181));
    }
}
