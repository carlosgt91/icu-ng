package com.carlosgt.atak.icung.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

/** Plain MPEG-TS over UDP, chosen with a udp:// URL under the SRT protocol. */
public class StreamSettingsUdpTest {

    @Test
    public void udpUrlSurvivesSelectingSrt() {
        assertEquals("udp://239.1.1.1:5004", StreamSettings.rewriteUrlScheme(
                "udp://239.1.1.1:5004", StreamSettings.PROTOCOL_SRT));
        assertEquals("rtsp://239.1.1.1:5004", StreamSettings.rewriteUrlScheme(
                "udp://239.1.1.1:5004", StreamSettings.PROTOCOL_RTSP));
    }

    @Test
    public void onlyIpv4MulticastIsAnnounced() {
        assertTrue(StreamController.isMulticast("239.1.1.1"));
        assertTrue(StreamController.isMulticast("224.0.0.1"));
        assertFalse(StreamController.isMulticast("192.168.1.10"));
        assertFalse(StreamController.isMulticast("240.0.0.1"));
        assertFalse(StreamController.isMulticast("video.local"));
        assertNull(StreamController.buildConnectionEntry(udp("udp://10.0.0.2:5004"), "p", "a"));
    }

    @Test
    public void aUdpUrlIsValidOnlyWithoutPassphrase() {
        StreamSettings s = udp("udp://239.1.1.1:5004");
        assertNull(s.validate());
        s.srtPassphrase = "0123456789ab";
        assertEquals(Integer.valueOf(R.string.status_error_udp_passphrase), s.validate());
    }

    @Test
    public void aUdpUrlNeedsAPort() {
        assertEquals(Integer.valueOf(R.string.status_error_udp_port),
                udp("udp://239.1.1.1").validate());
        assertNull(udp("udp://239.1.1.1:5004?ttl=4").validate());
    }

    private static StreamSettings udp(String url) {
        Map<String, Object> p = new HashMap<>();
        p.put("icung.protocol", StreamSettings.PROTOCOL_SRT);
        p.put("icung.url", url);
        p.put("icung.klv_country", "ESP");
        return StreamSettings.load(p);
    }
}
