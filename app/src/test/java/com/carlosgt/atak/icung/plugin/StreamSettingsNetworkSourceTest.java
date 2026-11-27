package com.carlosgt.atak.icung.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

/** The network source: another device's RTSP stream as the video input. */
public class StreamSettingsNetworkSourceTest {

    private static StreamSettings network(String sourceUrl) {
        Map<String, Object> p = new HashMap<>();
        p.put("icung.camera", StreamSettings.CAMERA_NETWORK);
        p.put("icung.source_url", sourceUrl);
        p.put("icung.url", "rtsp://video.example.org:8554/drone-air65");
        p.put("icung.klv_country", "ESP");
        return StreamSettings.load(p);
    }

    @Test
    public void readsTheNetworkSourceFromPrefs() {
        StreamSettings s = network(" rtsp://goggles.local:8554/hdzero ");
        assertEquals(StreamSettings.CAMERA_NETWORK, s.camera);
        assertEquals("rtsp://goggles.local:8554/hdzero", s.sourceUrl);
        assertNull(s.validate());
    }

    @Test
    public void aMissingOrWrongSourceAddressIsAnError() {
        assertEquals(Integer.valueOf(R.string.status_error_source_url), network("").validate());
        assertEquals(Integer.valueOf(R.string.status_error_source_url),
                network("http://goggles.local/hdzero").validate());
        assertEquals(Integer.valueOf(R.string.status_error_source_url),
                network("rtsp:///hdzero").validate());
    }

    @Test
    public void theSourceAddressDoesNotMatterForOtherCameras() {
        Map<String, Object> p = new HashMap<>();
        p.put("icung.camera", StreamSettings.CAMERA_BACK);
        p.put("icung.url", "rtsp://video.example.org:8554/cam");
        p.put("icung.klv_country", "ESP");
        assertNull(StreamSettings.load(p).validate());
    }

    @Test
    public void recognisesRtspAddresses() {
        assertTrue(StreamSettings.isRtspUrl("rtsp://goggles.local:8554/hdzero"));
        assertTrue(StreamSettings.isRtspUrl("rtsps://cam.example.org/live"));
        assertTrue(StreamSettings.isRtspUrl("rtsp://user:pass" + "@cam.example.org:554/s"));
        assertFalse(StreamSettings.isRtspUrl("rtsp://"));
        assertFalse(StreamSettings.isRtspUrl("rtsp://:8554/x"));
        assertFalse(StreamSettings.isRtspUrl("srt://cam.example.org:8890"));
        assertFalse(StreamSettings.isRtspUrl(null));
    }

    @Test
    public void aSourceAddressChangeIsASettingsChange() {
        StreamSettings a = network("rtsp://goggles.local:8554/hdzero");
        StreamSettings b = network("rtsp://goggles2.local:8554/hdzero");
        assertFalse(a.sameAs(b));
    }

    @Test
    public void redactsCredentialsForTheLog() {
        assertEquals("rtsp://***@cam.example.org:554/s",
                NetworkRtspSource.redact("rtsp://user:pass" + "@cam.example.org:554/s"));
        assertEquals("rtsp://cam.example.org/s", NetworkRtspSource.redact("rtsp://cam.example.org/s"));
    }
}
