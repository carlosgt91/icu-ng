package com.carlosgt.atak.icung.plugin;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import java.util.Locale;
import java.util.Map;

import com.pedro.srt.srt.packets.control.handshake.EncryptionType;

/**
 * Persisted stream configuration. Lives in ATAK's own default preferences
 * (not a plugin-private file) so it survives plugin reloads and ATAK
 * restarts, and so the REC map button can start a stream without the pane
 * ever having been opened in this session.
 */
public final class StreamSettings {

    public static final int PROTOCOL_RTSP = 0;
    public static final int PROTOCOL_RTSPS = 1;
    public static final int PROTOCOL_SRT = 2;

    // mismo orden que R.array.codec_entries
    public static final int CODEC_H264 = 0;
    public static final int CODEC_H265 = 1;

    // mismo orden que R.array.camera_entries
    public static final int CAMERA_BACK = 0;
    public static final int CAMERA_FRONT = 1;
    public static final int CAMERA_USB = 2;
    /** another device's RTSP stream (e.g. HDZero goggles over WiFi), see NetworkRtspSource */
    public static final int CAMERA_NETWORK = 3;

    // mismo orden que R.array.resolution_entries
    static final int[][] RESOLUTIONS = { { 640, 480 }, { 1280, 720 }, { 1920, 1080 } };
    // mismo orden que R.array.fps_entries
    static final int[] FPS_VALUES = { 15, 24, 30 };
    // mismo orden que R.array.bitrate_entries; 0 = automatico segun resolucion
    static final int[] BITRATES_KBPS = { 0, 250, 500, 1000, 2000, 4000, 6000 };
    private static final int[] AUTO_BITRATE_KBPS = { 1200, 2500, 4500 };

    static final EncryptionType[] SRT_ENCRYPTION_TYPES = {
            EncryptionType.AES128, EncryptionType.AES192, EncryptionType.AES256
    };

    private static final String KEY_PROTOCOL = "icung.protocol";
    private static final String KEY_CODEC = "icung.codec";
    private static final String KEY_URL = "icung.url";
    private static final String KEY_TRUST_ALL = "icung.trust_all_certs";
    private static final String KEY_SRT_PASSPHRASE = "icung.srt_passphrase";
    private static final String KEY_SRT_ENCRYPTION = "icung.srt_encryption";
    private static final String KEY_CAMERA = "icung.camera";
    private static final String KEY_KLV = "icung.klv";
    private static final String KEY_RESOLUTION = "icung.resolution";
    private static final String KEY_FPS = "icung.fps";
    private static final String KEY_BITRATE = "icung.bitrate";
    private static final String KEY_ADAPTIVE = "icung.adaptive_bitrate";
    private static final String KEY_MICROPHONE = "icung.microphone";
    private static final String KEY_CLASSIFICATION = "icung.klv_classification";
    private static final String KEY_COUNTRY = "icung.klv_country";
    private static final String KEY_MISSION = "icung.klv_mission";
    private static final String KEY_RECORD = "icung.record";
    private static final String KEY_SERVER_FEED = "icung.server_feed";
    private static final String KEY_FOV_RANGE = "icung.fov_range_m";
    private static final String KEY_SOURCE_URL = "icung.source_url";

    /** Camera cone length without camera pointing, in metres (.pref/MDM only, no pane control). */
    public static final int DEFAULT_FOV_RANGE_M = 60;
    static final int MIN_FOV_RANGE_M = 10;
    static final int MAX_FOV_RANGE_M = 500;

    // Empty until the operator types one or reads a QR: there is no server
    // address that could be right by default.
    private static final String DEFAULT_URL = "";

    public int protocol = PROTOCOL_RTSP;
    public int codec = CODEC_H264;
    public String url = DEFAULT_URL;
    public boolean trustAllCerts;
    public String srtPassphrase = "";
    public int srtEncryptionIndex;
    public int camera = CAMERA_BACK;
    /** MISB ST 0601 telemetry track; RTSP/RTSPS only for now */
    public boolean klv = true;
    public int resolutionIndex;
    public int fpsIndex = FPS_VALUES.length - 1;
    public int bitrateIndex;
    /** lower the bitrate while the network cannot keep up (VPN, mobile data) */
    public boolean adaptiveBitrate = true;
    /** false sends silence: the audio track stays, so it can be turned back on live */
    public boolean microphone = true;
    /** STANAG 4609 marking in the KLV: index into R.array.classification_entries */
    public int classificationIndex;
    /** GENC three-letter code of the classifying country */
    public String country = "";
    public String missionId = "";
    /** also keep an MP4 of every stream on the phone (Movies/ICU NG) */
    public boolean record;
    /** list the stream in the TAK Server's Video Feed Manager */
    public boolean serverFeed = true;
    /**
     * Camera cone length without camera pointing (USB camera, KLV off,
     * no attitude sensor). With pointing the cone ends at the real frame centre.
     */
    public int fovRangeM = DEFAULT_FOV_RANGE_M;
    /** where the network source reads from (rtsp://...), only with CAMERA_NETWORK */
    public String sourceUrl = "";

    public static StreamSettings load(Context atakContext) {
        return load(prefs(atakContext));
    }

    /**
     * Reads the settings; also what a .pref file (Import Manager, data
     * package, MDM) writes. A value of the wrong type or out of range there
     * only falls back to that one setting's default, never stops the plugin.
     */
    static StreamSettings load(SharedPreferences sharedPrefs) {
        return load(sharedPrefs.getAll());
    }

    static StreamSettings load(Map<String, ?> prefs) {
        StreamSettings s = new StreamSettings();
        s.protocol = inRange(getInt(prefs, KEY_PROTOCOL, PROTOCOL_RTSP), 0, 2, PROTOCOL_RTSP);
        s.codec = inRange(getInt(prefs, KEY_CODEC, CODEC_H264), 0, 1, CODEC_H264);
        s.url = getString(prefs, KEY_URL, DEFAULT_URL).trim();
        s.trustAllCerts = getBoolean(prefs, KEY_TRUST_ALL, false);
        s.srtPassphrase = getString(prefs, KEY_SRT_PASSPHRASE, "");
        s.srtEncryptionIndex = inRange(getInt(prefs, KEY_SRT_ENCRYPTION, 0),
                0, SRT_ENCRYPTION_TYPES.length - 1, 0);
        s.camera = inRange(getInt(prefs, KEY_CAMERA, CAMERA_BACK), 0, CAMERA_NETWORK, CAMERA_BACK);
        s.klv = getBoolean(prefs, KEY_KLV, true);
        s.resolutionIndex = inRange(getInt(prefs, KEY_RESOLUTION, 0),
                0, RESOLUTIONS.length - 1, 0);
        s.fpsIndex = inRange(getInt(prefs, KEY_FPS, FPS_VALUES.length - 1),
                0, FPS_VALUES.length - 1, FPS_VALUES.length - 1);
        s.bitrateIndex = inRange(getInt(prefs, KEY_BITRATE, 0), 0, BITRATES_KBPS.length - 1, 0);
        s.adaptiveBitrate = getBoolean(prefs, KEY_ADAPTIVE, true);
        s.microphone = getBoolean(prefs, KEY_MICROPHONE, true);
        s.classificationIndex = inRange(getInt(prefs, KEY_CLASSIFICATION, 0),
                0, KlvEncoder.TOP_SECRET - KlvEncoder.UNCLASSIFIED, 0);
        s.country = getString(prefs, KEY_COUNTRY, defaultCountry()).trim().toUpperCase(Locale.ROOT);
        s.missionId = getString(prefs, KEY_MISSION, "");
        s.record = getBoolean(prefs, KEY_RECORD, false);
        s.serverFeed = getBoolean(prefs, KEY_SERVER_FEED, true);
        s.fovRangeM = inRange(getInt(prefs, KEY_FOV_RANGE, DEFAULT_FOV_RANGE_M),
                MIN_FOV_RANGE_M, MAX_FOV_RANGE_M, DEFAULT_FOV_RANGE_M);
        s.sourceUrl = getString(prefs, KEY_SOURCE_URL, "").trim();
        return s;
    }

    /** Whether a preference key belongs to ICU NG (all of them start with "icung."). */
    static boolean isOwnKey(String key) {
        return key != null && key.startsWith("icung.");
    }

    /** Same values everywhere, i.e. nothing for the pane or the stream to pick up. */
    boolean sameAs(StreamSettings o) {
        return o != null && sameLiveOptions(o) && protocol == o.protocol && codec == o.codec
                && url.equals(o.url) && trustAllCerts == o.trustAllCerts
                && srtPassphrase.equals(o.srtPassphrase)
                && srtEncryptionIndex == o.srtEncryptionIndex && camera == o.camera
                && klv == o.klv && resolutionIndex == o.resolutionIndex && fpsIndex == o.fpsIndex
                && classificationIndex == o.classificationIndex && country.equals(o.country)
                && missionId.equals(o.missionId) && record == o.record
                && serverFeed == o.serverFeed && fovRangeM == o.fovRangeM
                && sourceUrl.equals(o.sourceUrl);
    }

    /** The options a running stream takes on the fly. */
    boolean sameLiveOptions(StreamSettings o) {
        return o != null && bitrateIndex == o.bitrateIndex
                && adaptiveBitrate == o.adaptiveBitrate && microphone == o.microphone;
    }

    // A .pref entry may carry the value with another class than the one
    // saved here (Integer as String, "1" for a boolean...): read it anyway.
    private static int getInt(Map<String, ?> prefs, String key, int def) {
        Object v = prefs.get(key);
        if (v instanceof Integer) return (Integer) v;
        if (v instanceof Number) return ((Number) v).intValue();
        if (v instanceof String) {
            try {
                return Integer.parseInt(((String) v).trim());
            } catch (NumberFormatException e) {
                return def;
            }
        }
        return def;
    }

    private static boolean getBoolean(Map<String, ?> prefs, String key, boolean def) {
        Object v = prefs.get(key);
        if (v instanceof Boolean) return (Boolean) v;
        if (v instanceof Number) return ((Number) v).intValue() != 0;
        if (v instanceof String) {
            String t = ((String) v).trim();
            if (t.equalsIgnoreCase("true") || t.equals("1")) return true;
            if (t.equalsIgnoreCase("false") || t.equals("0")) return false;
        }
        return def;
    }

    private static String getString(Map<String, ?> prefs, String key, String def) {
        Object v = prefs.get(key);
        return v == null ? def : String.valueOf(v);
    }

    public void save(Context atakContext) {
        prefs(atakContext).edit()
                .putInt(KEY_PROTOCOL, protocol)
                .putInt(KEY_CODEC, codec)
                .putString(KEY_URL, url)
                .putBoolean(KEY_TRUST_ALL, trustAllCerts)
                .putString(KEY_SRT_PASSPHRASE, srtPassphrase)
                .putInt(KEY_SRT_ENCRYPTION, srtEncryptionIndex)
                .putInt(KEY_CAMERA, camera)
                .putBoolean(KEY_KLV, klv)
                .putInt(KEY_RESOLUTION, resolutionIndex)
                .putInt(KEY_FPS, fpsIndex)
                .putInt(KEY_BITRATE, bitrateIndex)
                .putBoolean(KEY_ADAPTIVE, adaptiveBitrate)
                .putBoolean(KEY_MICROPHONE, microphone)
                .putInt(KEY_CLASSIFICATION, classificationIndex)
                .putString(KEY_COUNTRY, country)
                .putString(KEY_MISSION, missionId)
                .putBoolean(KEY_RECORD, record)
                .putBoolean(KEY_SERVER_FEED, serverFeed)
                .putInt(KEY_FOV_RANGE, fovRangeM)
                .putString(KEY_SOURCE_URL, sourceUrl)
                .apply();
    }

    public int videoWidth() {
        return RESOLUTIONS[resolutionIndex][0];
    }

    public int videoHeight() {
        return RESOLUTIONS[resolutionIndex][1];
    }

    public int fps() {
        return FPS_VALUES[fpsIndex];
    }

    /** Target video bitrate in bits/s; also the ceiling for the adaptive one. */
    public int videoBitrate() {
        int kbps = BITRATES_KBPS[bitrateIndex];
        return (kbps == 0 ? AUTO_BITRATE_KBPS[resolutionIndex] : kbps) * 1024;
    }

    /** What the encoder is built with: a change before starting needs a new stream. */
    String encoderKey() {
        return videoWidth() + "x" + videoHeight() + "@" + fps() + "/" + videoBitrate() + ":" + codec;
    }

    /** ST 0102 classification value for the KLV security set */
    public int classification() {
        return KlvEncoder.UNCLASSIFIED + classificationIndex;
    }

    // GENC three-letter codes match ISO 3166 alpha-3 for nearly every
    // country, so the phone's region is a sensible first value.
    private static String defaultCountry() {
        try {
            return Locale.getDefault().getISO3Country().toUpperCase(Locale.ROOT);
        } catch (RuntimeException e) {
            return "";
        }
    }

    static boolean isCountryCode(String code) {
        return code != null && code.matches("[A-Z]{3}");
    }

    public EncryptionType srtEncryptionType() {
        return SRT_ENCRYPTION_TYPES[srtEncryptionIndex];
    }

    public String expectedScheme() {
        return protocol == PROTOCOL_RTSPS ? "rtsps" : protocol == PROTOCOL_SRT ? "srt" : "rtsp";
    }

    /** @return null if valid, otherwise the string resource id of the error. */
    public Integer validate() {
        String scheme = parseUrlScheme(url);
        // Plain MPEG-TS over UDP goes out through the SRT muxer.
        boolean udp = protocol == PROTOCOL_SRT && scheme.equals("udp");
        if (!udp && !expectedScheme().equals(scheme)) {
            return R.string.status_error_scheme_format;
        }
        if (udp && !url.matches("udp://[^:/?]+:[0-9]{1,5}([/?].*)?")) {
            return R.string.status_error_udp_port;
        }
        if (udp && !srtPassphrase.isEmpty()) {
            return R.string.status_error_udp_passphrase;
        }
        if (protocol == PROTOCOL_SRT && !srtPassphrase.isEmpty()
                && (srtPassphrase.length() < 10 || srtPassphrase.length() > 79)) {
            return R.string.status_error_srt_passphrase_length;
        }
        if (camera == CAMERA_NETWORK && !isRtspUrl(sourceUrl)) {
            return R.string.status_error_source_url;
        }
        if (klv && !isCountryCode(country)) {
            return R.string.status_error_klv_country;
        }
        return null;
    }

    /** rtsp:// or rtsps:// with a host: what the network source can read. */
    static boolean isRtspUrl(String url) {
        if (url == null) return false;
        String scheme = parseUrlScheme(url);
        if (!scheme.equals("rtsp") && !scheme.equals("rtsps")) return false;
        String rest = url.substring(scheme.length() + 3);
        int at = rest.lastIndexOf('@', indexOfPathStart(rest));
        String host = rest.substring(at + 1, indexOfPathStart(rest));
        return !host.isEmpty() && !host.startsWith(":");
    }

    private static int indexOfPathStart(String rest) {
        int end = 0;
        while (end < rest.length() && "/?#".indexOf(rest.charAt(end)) < 0) end++;
        return end;
    }

    static String parseUrlScheme(String url) {
        int schemeEnd = url.indexOf("://");
        return schemeEnd >= 0 ? url.substring(0, schemeEnd) : "";
    }

    // position: 0=RTSP, 1=RTSPS, 2=SRT (mismo orden que R.array.protocol_entries)
    static String rewriteUrlScheme(String url, int position) {
        String scheme = position == PROTOCOL_RTSPS ? "rtsps"
                : position == PROTOCOL_SRT ? "srt" : "rtsp";
        if (position == PROTOCOL_SRT && url.startsWith("udp://")) return url;
        String from = parseUrlScheme(url);
        String converted = null;
        if (position == PROTOCOL_SRT && (from.equals("rtsp") || from.equals("rtsps"))) {
            converted = rtspToSrt(url);
        } else if (position != PROTOCOL_SRT && from.equals("srt")) {
            converted = srtToRtsp(url, scheme);
        }
        if (converted != null) return converted;
        int schemeEnd = url.indexOf("://");
        String rest = schemeEnd >= 0 ? url.substring(schemeEnd + 3) : url;
        return scheme + "://" + rest;
    }

    // rtsp://user:pass@host:8554/path -> MediaMTX's SRT form, on its own port:
    // srt://host:8890?streamid=publish:path:user:pass. Null when the URL has
    // no path or something the streamid cannot carry.
    private static String rtspToSrt(String url) {
        try {
            java.net.URI uri = new java.net.URI(url);
            String path = uri.getRawPath() == null ? "" : uri.getRawPath().replaceAll("^/+", "");
            // "publish:..." is an SRT streamid that was left behind an rtsp scheme,
            // not an RTSP path: wrapping it again would corrupt it.
            if (uri.getHost() == null || path.isEmpty() || uri.getRawQuery() != null
                    || path.startsWith("publish:") || path.startsWith("read:")) return null;
            String streamId = "publish:" + path;
            String userInfo = uri.getRawUserInfo();
            if (userInfo != null) {
                int colon = userInfo.indexOf(':');
                if (colon < 0) return null;
                String user = decodePercent(userInfo.substring(0, colon));
                String pass = decodePercent(userInfo.substring(colon + 1));
                // RootEncoder sends the streamid as written: no separators in it.
                if (!(user + pass).matches("[^:&#?\\s]*")) return null;
                streamId += ":" + user + ":" + pass;
            }
            return "srt://" + uri.getHost() + ":8890?streamid=" + streamId;
        } catch (java.net.URISyntaxException | IllegalArgumentException e) {
            return null;
        }
    }

    // The way back, from either form of the streamid: ?streamid=publish:... or
    // srt://host:port/publish:... Null for any other kind of streamid.
    private static String srtToRtsp(String url, String scheme) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "srt://(\\[[^\\]]+\\]|[^:/?@]+)(?::[0-9]+)?(?:/?\\?streamid=|/)(?:publish|read):"
                        + "([^:&?]+)(?::([^:&?]*):([^:&?]*))?(?:[&?].*)?").matcher(url);
        if (!m.matches()) return null;
        String userInfo = m.group(3) == null ? ""
                : encodeUserInfo(m.group(3)) + ":" + encodeUserInfo(m.group(4)) + "@";
        return scheme + "://" + userInfo + m.group(1)
                + (scheme.equals("rtsps") ? ":8555/" : ":8554/") + m.group(2);
    }

    private static String decodePercent(String s) {
        try {
            return java.net.URLDecoder.decode(s.replace("+", "%2B"), "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String encodeUserInfo(String s) {
        return s.replace("%", "%25").replace("@", "%40").replace("/", "%2F");
    }

    // true when the URL carries a userinfo part (before the @), the only place
    // RootEncoder takes RTSP credentials from
    static boolean urlHasCredentials(String url) {
        if (url == null) return false;
        int start = url.indexOf("://");
        if (start < 0) return false;
        int end = start + 3;
        while (end < url.length() && "/?#".indexOf(url.charAt(end)) < 0) end++;
        return url.substring(start + 3, end).indexOf('@') >= 0;
    }

    private static SharedPreferences prefs(Context atakContext) {
        return PreferenceManager.getDefaultSharedPreferences(atakContext);
    }

    // Out of range (a hand-written .pref): the default, not the nearest
    // valid value - camera 9 must not turn into the USB camera.
    private static int inRange(int v, int min, int max, int def) {
        return v < min || v > max ? def : v;
    }
}
