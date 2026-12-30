package com.carlosgt.atak.icung.plugin;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class StreamSettingsUrlSwitchTest {

    private static String to(String url, int protocol) {
        return StreamSettings.rewriteUrlScheme(url, protocol);
    }

    @Test
    public void rtspWithCredentialsBecomesAPublishStreamId() {
        assertEquals("srt://host:8890?streamid=publish:live/cam:user:p@ss",
                to("rtsp://user:p%40ss@host:8554/live/cam", StreamSettings.PROTOCOL_SRT));
    }

    @Test
    public void rtspWithoutCredentials() {
        assertEquals("srt://host:8890?streamid=publish:cam",
                to("rtsp://host:8554/cam", StreamSettings.PROTOCOL_SRT));
    }

    @Test
    public void backToRtspAndRtsps() {
        String srt = "srt://host:8890?streamid=publish:live/cam:user:p@ss";
        assertEquals("rtsp://user:p%40ss@host:8554/live/cam", to(srt, StreamSettings.PROTOCOL_RTSP));
        assertEquals("rtsps://user:p%40ss@host:8555/live/cam", to(srt, StreamSettings.PROTOCOL_RTSPS));
    }

    @Test
    public void streamIdInThePathConvertsAndSurvivesTheRoundTrip() {
        String rtsp = to("srt://host:8890/publish:cam:user:key", StreamSettings.PROTOCOL_RTSP);
        assertEquals("rtsp://user:key@host:8554/cam", rtsp);
        assertEquals("srt://host:8890?streamid=publish:cam:user:key",
                to(rtsp, StreamSettings.PROTOCOL_SRT));
    }

    @Test
    public void aLeftoverStreamIdIsNotWrappedAgain() {
        assertEquals("srt://host:8890/publish:cam",
                to("rtsp://host:8890/publish:cam", StreamSettings.PROTOCOL_SRT));
    }

    @Test
    public void sameProtocolChangesNothing() {
        String srt = "srt://host:8890?streamid=publish:cam";
        assertEquals(srt, to(srt, StreamSettings.PROTOCOL_SRT));
    }

    @Test
    public void whatCannotBeConvertedOnlyChangesScheme() {
        assertEquals("srt://host:8554", to("rtsp://host:8554", StreamSettings.PROTOCOL_SRT));
        assertEquals("srt://u:a%3Ab@host/cam", to("rtsp://u:a%3Ab@host/cam", StreamSettings.PROTOCOL_SRT));
        assertEquals("rtsp://host:8890", to("srt://host:8890", StreamSettings.PROTOCOL_RTSP));
    }
}
