package com.carlosgt.atak.icung.plugin;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class KlvTelemetryGroundTest {
    @Test
    public void levelOrUpwardsCameraMeetsNoGround() {
        assertFalse(KlvTelemetry.meetsGround(0));
        assertFalse(KlvTelemetry.meetsGround(80));
        assertFalse(KlvTelemetry.meetsGround(-0.5));
        assertTrue(KlvTelemetry.meetsGround(-1));
    }
}
