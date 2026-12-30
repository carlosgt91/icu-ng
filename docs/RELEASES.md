# ICU NG — tak.gov submissions

One entry per submitted version: what went in, what tak.gov returned, and why the
next version exists. A resubmission is always a new version.

| Version | versionCode | Submitted | tak.gov result |
|---|---|---|---|
| 1.0   | — | 2026-10-23 | Signed (2026-10-24) |
| 1.1   | — | 2026-10-24 | No return filed |
| 1.1.1 | 101015080 | 2026-10-25 | **Build failed** (returned 2026-10-25) |
| 1.1.2 | 101025080 | 2026-10-26 | Superceded before submission |
| 1.1.3 | 101035080 | 2026-10-26 | Superceded before submission |
| 1.1.4 | 101045080 | 2026-10-26 | Superceded |
| 1.1.5 | 101055080 | 2026-10-26 | Pending |
| 1.1.6 | 101065080 | 2026-10-28 | Signed (2026-10-28) |
| 1.1.7 | 101075080 | — | Not yet submitted |
| 1.1.8 | 101085080 | 2026-10-31 | Signed (2026-10-31) |
| 1.1.9 | 101095080 | 2026-10-31 | Signed (2026-10-31) |
| 1.2.0 | 102005080 | 2026-11-11 | Signed (2026-11-11), **not distributed** |
| 1.2.1 | 102015080 | 2026-11-11 | Signed (2026-11-11) |
| 1.2.2 | 102025080 | 2026-11-12 | Signed (2026-11-12) |
| 1.2.3 | 102035080 | 2026-11-21 | Signed (2026-11-21) |
| 1.2.4 | 102045080 | 2026-11-25 | Signed (2026-11-25), **not distributed** |
| 1.2.5 | 102055080 | 2026-11-27 | Signed (2026-11-27) |
| 1.2.6 | 102065080 | 2026-12-01 | Signed (2026-12-01) |
| 1.2.6 (ATAK 5.9) | 102065090 | 2026-12-19 | Signed (2026-12-19) |

## 1.2.14 (102145080 / 102145090) — signed 2026-12-30

- Includes everything prepared for 1.2.13, which is signed and not published:
  its two faults below were found on a phone.
- Switching SRT → RTSP → SRT no longer corrupts a URL written as
  `srt://host:port/publish:path:user:pass`.
- A stream started with the microphone off carries no audio track; in 1.2.13
  it sent a silent one at about 64 kbps.
- RTSPS now checks that the certificate belongs to the server in the URL, not
  only that a trusted authority signed it. A server reached by an address its
  certificate does not name needs "trust all certificates".
- The signed ATAK 5.9 build was run on a Galaxy S21 with ICU NG Capture: URL
  round trip, microphone off and re-enabled while streaming, Photo, SRT and
  RTSP publishing. The ATAK 5.8 build and RTSPS against a server were not run.

## 1.2.13 (102135080 / 102135090) — signed 2026-12-30, not published

- Includes everything prepared for 1.2.12, which is superseded.
- Photo button (geotagged snapshot) and plain MPEG-TS over UDP output (udp://).
- One-tap low-bandwidth profile (480p, 15 fps, 250 kbps, no audio).
- Switching the protocol between RTSP and SRT now rewrites the whole URL
  (`publish:path:user:pass`), instead of leaving an unusable one.
- RootEncoder 2.8.2: bounded SRT retransmissions, unique SRT socket ids, a
  sender no longer stays blocked in a socket write on disconnect.
- Checked on an ATAK 5.9 emulator: RTSP, SRT and UDP streams carry video, audio
  and KLV; six start/stop cycles without a crash. Not tried on a phone.

## 1.2.12 (102125080 / 102125090) — prepared 2026-12-28, not published

- Over SRT, the KLV sequence_number is held at 0 only when publishing to
  MediaMTX (`publish:` stream id). Any other receiver gets the incrementing
  number that H.222.0 asks for.
- Checked on a Galaxy S21 (ATAK 5.9) with ICU NG Capture sending straight to an
  SRT receiver: 112 s, 351 KLV packets, `stanag4609-verify` 0.4.0 PASS with no
  errors. Position set by hand. Not tried with a NATO receiver. Publishing to
  MediaMTX still delivers the KLV.

## 1.2.11 (102115080 / 102115090) — signed 2026-12-28

- Over SRT, the KLV metadata_AU_cell_header now carries sequence_number 0.
  MediaMTX (seen with 1.22.1) discards a cell whose number is not 0 inside its
  PES, so 255 of every 256 packets were lost: an outdoor test with 1.2.10
  delivered one packet every 85 s. H.222.0 asks for an incrementing number; the
  local `.ts` recording keeps it.
- Checked on a Galaxy S21 with ICU NG Capture through MediaMTX: 187 packets in
  60 s with the screen on, 180 with it off. The same stream, as re-muxed by the
  server, still fails the STANAG 4609 verifier.
- Signed 5.9 build on the same phone: 186 packets in 60 s with the screen on,
  180 with it off, no parse errors. The 5.8 build has not been run on a device.
- `tools/klv-check`: no longer reports "no KLV data stream" on a capture that
  has one.

## 1.2.10 (102105080 / 102105090) — signed 2026-12-27, not published

Signed by tak.gov for ATAK 5.8 and 5.9. Not published: its changes ship in 1.2.11.

- The sensor roll (tag 20) is sent with the camera looking straight down or up:
  the heading is then the one the top of the picture points to, and the roll 0.
- KLV every 300 ms (was 400), after a 0.8 s gap seen with 1.2.9.
- The time stamps of the video (ST 0604) and of the KLV come from GNSS time when
  Android has it (10 and later), and only then report the clock as locked.
- ICU NG Capture records MPEG-TS (`.ts`) with the KLV inside (ST 1402) when the
  KLV is on; MP4 as before when it is off.
- Checked on an emulator only: the recorded file parses with no KLV errors; its
  frame rate there is too unsteady to judge the ST 1402 timing. To be measured on
  a phone, outdoors, with the signed build.

## 1.2.9 (102095080 / 102095090) — signed 2026-12-26

Signed by tak.gov for ATAK 5.8 and 5.9. Checked on a Galaxy S21 with ATAK 5.9:
SRT stream with the phone upright passes the `tools/klv-check` verifier
(0 errors); lying flat, camera straight down, tag 20 (sensor roll) is not sent,
and one KLV gap of 0.8 s was seen (limit 0.7 s). The 5.8 build has not been run
on a device. Fortify findings: [FORTIFY.md](FORTIFY.md).

- KLV is now sent over SRT, inside the MPEG-TS as synchronous metadata
  (MISB ST 1402): new module `rootencoder-srt/`, a modified copy of
  RootEncoder's srt module. It also fixes its shared continuity counter, its PCR
  clock and its MPEG-4 AAC headers.
- KLV every 400 ms (was 500), for the 0.7 s limit of ST 1402.
- Open: live on an emulator, some telemetry intervals went past 0.7 s and some
  PCR intervals past 100 ms. To be measured on a phone with the signed build.
- Fortify may report the SRT cipher code of the new module (AES as SRT requires
  it), as it did for `rootencoder-rtsp/`.

## 1.2.6 — signed 2026-12-01

Fortify: 4 results, all reviewed as false positives or required by a standard: a comment that mentions `user:password` (NetworkRtspSource), SHA-1 for name-based UUIDs (RFC 4122, KLV), HMAC-SHA1 and AES used as the AES-CM block primitive in SRTP (RFC 3711, rootencoder). The same source, with only `ext.ATAK_VERSION` changed, was signed for ATAK 5.9 on 2026-12-19.

- The camera cone now reaches the rest of the network. ATAK builds its own
  position report without the detail handlers, so the `<sensor>` cone was drawn
  only on the streaming device (field test 30-11: the receiving tablet showed the
  KLV frame centre but no cone). ICU NG publishes `<sensor>` in the self report,
  like the video link, and removes it when the cone goes.

## 1.2.5 — signed 2026-11-27

- New video source *Network (RTSP)*: ICU NG plays another device's RTSP stream on
  the local network (e.g. the WiFi live view of HDZero FPV goggles) and streams it
  like a camera, with the video on the self marker and the server feed. The plugin
  streams it itself, also with ICU NG Capture installed. No KLV. Keys
  `icung.camera` = 3 and `icung.source_url`. Uses AndroidX Media3 1.8.0 (Apache-2.0).

- Without a fix since ATAK started, the KLV, the CoT video detail and the camera
  cone claimed position 0,0: ATAK leaves its self marker there and calls it valid.
  They now wait for a real position, GNSS or set by hand.
- SRT: the CoT announcement no longer carries the publisher's user and password when
  they are part of the streamid.
- The QR scanner releases the camera when it closes.
- No camera cone with a NaN heading while standing still without pointing.
- ICU NG Capture ignores start and stop commands from other apps.
- An altitude outside the KLV tags' range (terrain "no data") is left out instead of
  being sent as -900 m.

## 1.2.4 — signed 2026-11-25, not distributed

- With the camera level or looking up its axis meets no ground, and the cone was
  drawn 500 m long. It now keeps the real direction with the `icung.fov_range_m`
  length (60 m). The KLV frame center is unchanged.

## 1.2.3 — signed 2026-11-21

- Without camera pointing (SRT, USB camera, KLV off, no attitude sensor) the
  camera cone is 60 m long instead of 200 m: 200 m filled a squad-scale map for a
  phone in hand or a body camera. New `.pref`/MDM key `icung.fov_range_m`
  (10–500 m, default 60). With pointing the cone still ends at the real frame
  centre, which is also what the SA's `<sensor>` tells the network.

## 1.2.2 — signed 2026-11-12, released 2026-11-13

- The main page is one row (camera, Quality, Settings, Stream/Stop), so the
  preview shows. Protocol, URL, QR and the KLV marking move to a *Settings*
  page ("Connection and KLV"), like *Quality*. The "Camera" caption is gone:
  the spinner already says Back/Front/USB.
- Manual (6 languages): new panel screenshot and a "Connection and KLV" slide.
- Lint clean: `SelfVideoDetailHandler` no longer uses `java.util.function.Supplier`
  (API 24, the plugin's minSdk is 21); camera and microphone declared optional.
- Fortify: two comments reworded (Password in Comment). The other three findings
  are required by the standards: SHA-1 for the RFC 4122 v5 UUIDs of MISB ST 1204,
  and HMAC-SHA1 / AES-ECB building AES-CM in RootEncoder's SRTP (RFC 3711).

## 1.2.1 — signed 2026-11-11, released 2026-11-12

1.2.0 without ICU NG Capture: stopping a stream that was recording closed ATAK.
RootEncoder 2.8.1's recorder calls `kotlinx.coroutines.BuildersKt.runBlockingK`,
and inside ATAK's process ATAK's older kotlinx-coroutines is the one loaded
(`NoSuchMethodError`). The Capture app has its own copy and was fine (S21 test,
165 s MP4 through a network cut). 1.2.1 records with Capture only: without it
the box is off and says it needs the app. Found on the signed 1.2.0, S21 with
official ATAK 5.8.0.5, 2026-11-11.

Signed 1.2.1 tested on the S21 (ATAK 5.8.0.5), 2026-11-12: without Capture the
record box is off and stopping a stream leaves ATAK running; with Capture 1.2.1
the MP4 records, the Video Feed Manager entry goes active/inactive (HTTP 200),
and a 20 s Wi-Fi + data cut reconnects in 3 s with the MP4 intact (204 s, no gaps).

## 1.2.0 — signed 2026-11-11, not distributed

- The plugin retries a dropped connection by itself while ATAK is in front
  (2, 4, 8, 16 s, then every 30 s) instead of stopping in error. The Capture app
  already did.
- Settings can come from a `.pref` file (Import Manager, data package, MDM) and
  apply without restarting ATAK; a bad value only resets that setting. See
  `docs/PREF_FILE.md` and `docs/icu-ng-settings-template.pref`.
- Optional local MP4 recording of every stream (Movies/ICU NG), in the plugin and
  in the Capture app. It survives dropped connections: only the network side
  reconnects. No KLV in the MP4.
- The stream is listed in the TAK Server's Video Feed Manager (POST /Marti/vcm with
  the connection's client certificate), marked inactive on stop. On by default.

## 1.1.1 — rejected

Contents: 1.1 plus the synthetic CFR clock for WinTAK (`ba81d48`) and the RTSP
8554 announcement in the CoT when streaming over RTSPS (`da51164`). The version was
bumped (`f1d6c5e`) without recording why.

tak.gov's build failed at `:app:mergeCivReleaseNativeLibs`:

```
Could not resolve com.github.pedroSG94.RootEncoder:rtsp:2.8.1.
  > No matching variant of project :rootencoder-rtsp was found ... No variants exist.
```

**Cause:** the submission zip did not contain `rootencoder-rtsp/`.
`settings.gradle` includes it, so on tak.gov it was an empty project. The zip was
built without `SUBMISSION_EXTRA_PATHS=rootencoder-rtsp`, and without the
clean-extract build that would have caught it.

Fortify also flagged two items (no APK, so they did not block on their own):

- *Hardcoded Password* (critical), in `StreamControllerConnectionEntryTest`: a
  `publish:password@` URL. The test also carried a real server IP and stream
  name.
- *Password in Comment* (low), in `StreamSettings.urlHasCredentials`.

## 1.1.2

- The zip includes `rootencoder-rtsp/` again. `submission-zip.sh` now adds every
  module that `settings.gradle` includes and fails the zip when one is missing.
- The tests use `video.example.com` and build the userinfo without a literal
  password; the comment has been reworded.
- Same functionality as 1.1.1.

## 1.1.3

- Wraps the CoT video announcement in `<__video>` with canonical `url` (`?tcp`),
  `uid`, and `sensor` attributes, matching OpenTAK_ICU and UAS Tool.
- Sets `rtspReliable = 1` in `ConnectionEntry` and builds `ConnectionEntry` as a child
  of `<__video>`.
- Fixes receiving ATAK clients showing disabled/unresponsive 'Play' (Reproducir)
  buttons on the map marker when streaming.

## 1.1.4

- Injects `<__video>` directly into ATAK's SA/PPLI beacon using `CotMapComponent.getInstance().addAdditionalDetail()`
  and broadcasts `REPORT_LOCATION` on stream start/stop.
  (In ATAK, `CotDetailManager` only handles external drawing layers and is never called for the self marker).
- Guarantees immediate CoT broadcast with `<__video>` upon streaming without waiting for periodic location cycle.

## 1.1.5

- Adds dedicated Quality settings page with back navigation, hiding main controls for a cleaner pane interface.
- Adds H.265 (HEVC) video codec selection alongside standard H.264 (AVC) to halve bandwidth usage on degraded/tactical radio links.
- Adds 250 kbps ultra-low bitrate preset for narrow-band MANET/SATCOM environments.
- Fixes KLV telemetry recovery when switching cameras mid-stream from USB to phone camera.

## 1.1.6

- KLV carries the frame's four ground corners (ST 0601 tags 26-33 as offsets
  from the frame center, and tags 82-89 as full lat/lon), so a receiving ATAK
  can drape the video on its map. Corners come from the phone's attitude and
  the camera's field of view (`Footprint`); a corner ray that does not reach
  the ground leaves the tags out.

## 1.1.7

STANAG 4609 (MISB) compliance, and the three problems tak-video-restreamer's
stream check reported on 1.1.6 (VFR, H.264 High, KLV codec "unknown").

- KLV carries the MISB ST 0102 Security Local Set (tag 48: classification,
  GENC three-letter classifying/object country, version 12) and an optional
  Mission ID (tag 3). Classification, country and mission are set under the
  KLV checkbox; the country defaults to the phone's region and must be three
  letters for a stream with KLV to start.
- Every H.264/H.265 frame carries a MISB ST 0604 Precision Time Stamp
  (`MISPmicrosectime` user-data SEI) when KLV is on, so receivers can match
  picture and metadata.
- Constant frame rate: the GL pipeline repeats the last picture when the
  camera drops one (`setForceRender`) and caps the rate (`forceFpsLimit`);
  the RTP CFR grid now uses the chosen fps instead of a fixed 30 (15/24 fps
  streams were snapped to a 30 fps grid and looked variable).
- H.264 is encoded in Main profile (level by resolution) instead of the
  encoder's default High; if an encoder refuses it, its own choice is kept.
- Same encoder changes in ICU NG Capture.
- The restreamer's "KLV track not tagged as KLV (codec: unknown)" is ffmpeg
  not mapping RFC 6597 `smpte336m` back to its KLV codec; nothing to change
  in the publisher.
- Not tested on a device before submission: verify with the restreamer's
  stream check and a KLV validator (jMISB) on the returned build.

## 1.1.8

Full MISB ST 0902 minimum metadata set, a sensor cone that follows the
camera and reaches other ATAK users, and a validator for the KLV that
actually reaches the server.

- KLV adds the ST 0902 (MISMMS) items 1.1.7 lacked: platform pitch and roll
  (tags 6/7, 0: the platform is the operator, held level; camera pitch and
  twist stay sensor-relative), sensor relative roll (tag 20, the picture's
  real twist from the rotation sensor), target width (tag 22, frame width at
  the frame center) and the MISB ST 1204 MIIS Core Identifier (tag 94:
  virtual sensor and platform IDs, name-based v5 UUIDs from the ATAK device
  UID and the camera, so they stay the same across sessions).
- Generated packets pass jMISB 1.12 and the stanag4609 0.4.0 verifier
  (strict ST 0601, ST 0902 MISMMS with the ST 0102 security items) with no
  issues. H.264 Main at levels 3/3.1/4 is within the MISP-approved levels.
- Sensor cone: it used the GPS track heading, a fixed 60 degrees and 200 m.
  It now takes the camera's true azimuth, the lens's horizontal field of
  view and the ground distance to the frame center from the KLV telemetry,
  falling back to the old cone without KLV (SRT, USB camera, KLV off).
- The cone was never in the self SA: ATAK's SensorDetailHandler only writes
  `<sensor>` for markers with the `sensorFov` meta value, and only from the
  meta values addFovToMap sets (SensorFOV.setMetrics does not). The self
  marker now carries the value while streaming and every update goes
  through addFovToMap (checked against the 5.8 SDK bytecode).
- `tools/klv-check/validate-stream.sh` (not in the submission zip): records
  the stream from the server over SRT (MediaMTX remuxes the RFC 6597 track
  into MPEG-TS) and checks it with jMISB per packet and the stanag4609
  verifier on the whole capture. Versions and SHA-256 sums pinned.
- Manual (6 languages): the cone, and the STANAG 4609 line that 1.1.7 only
  added in English and Ukrainian.
- Not tested on a device before submission: check that another ATAK sees
  the cone and that it goes when streaming stops, and run
  `validate-stream.sh` on a live stream.

## 1.1.9

Fixes from the first live check of the signed 1.1.8: an S21 streaming RTSP
to tak-video-restreamer, recorded over SRT with `tools/klv-check`.

What 1.1.8 got right on the device: jMISB parsed every packet (0 errors,
time stamps increasing, all ST 0902 tags present), ST 0604 time stamps on
1743 of 1743 frames, H.264 Main level 3.0, frame corners and the sensor cone
on another ATAK as intended. What the ST 0902 / ST 1402 checks found:

- Mission ID (tag 3) missing when the field is left empty; ST 0902 requires
  it. Now it defaults to the callsign and the UTC date the stream starts
  (e.g. `ALFA-1-20261031`).
- Sensor relative roll (tag 20) missing whenever the camera looked steeply
  down (-85 degrees and below in the test), the very case where the video
  drapes on the map: the twist was taken from the vertical parts of the
  image axes, which vanish there. It is now measured against the camera
  axis's own level frame (`Footprint.roll`), undefined only within about a
  degree of vertical, where the last value is kept.
- KLV every second; ST 1402 allows at most 0.7 s between metadata time
  stamps. Now twice per second.
- Manual: 1.1.8 left the old STANAG 4609 line next to the new one in the
  Spanish, German, French and Portuguese manuals; the KLV rate and the
  mission default are updated in all six.

Found but not in the plugin: the restreamer's MPEG-TS (MediaMTX, and ffmpeg
alike) carries KLV as stream_type 0x06 with PTS and stream_id 0xFC, which
ST 1402 allows neither as asynchronous (0xBD, no PTS) nor as synchronous
(0x15) carriage, and flags its AAC as MPEG-4 ADTS under stream_type 0x0F.
A NATO-grade 4609 output needs a conformant remuxer on the server.

## Next version (not submitted)

- *Photo* button on the preview: the current frame goes on the map as a marker
  at your position, with the picture attached.
- `udp://host:port` under the SRT protocol: the same MPEG-TS, KLV included,
  sent directly as UDP datagrams, unicast or multicast. Not encrypted; a
  passphrase is refused. Needs the matching ICU NG Capture.
- Checked on the ATAK 5.9 emulator: two captures, stanag4609 0.4.0 passes
  everything but the PCR interval (6 and 1 gaps of 101-213 ms, each a stall
  of the encoder). In the second, loaded, run the video time stamps fell far
  behind the audio's: check both on a real phone before release.
