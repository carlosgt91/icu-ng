#import "@preview/polylux:0.4.0": *
#import "formatting.typ": *

#show: userguide.with(
   plugin-name: "ICU NG",
   plugin-version: "1.2.10",
   platform: "ATAK",
   platform-version: "5.9.0",
)

#tak-slide[
= What is ICU NG
#toolbox.side-by-side(columns: (1fr, 8fr))[
#image("plugin_icon.png", width: 90%)
][
ICU NG streams the device camera (video and audio) to a video server via
RTSP, RTSPS, or SRT, with KLV telemetry (MISB ST 0601), and announces it on the map
so other ATAK users can view it from their Video list under your callsign.

It consists of two components installed together:
- *ICU NG Plugin* (inside ATAK): the on-map REC button, the settings panel, and
  the video announcement.
- *ICU NG Capture app*: handles the streaming. It keeps streaming with the screen off
  or with another app in front, something a plugin cannot do on its own.

Without ICU NG Capture, the plugin streams on its own, but video stops when the screen
is turned off.
]
]

#tak-slide[
= Installation
+ Install *ICU NG Capture* and then the *ICU NG* plugin.
+ Open ICU NG Capture once from the app drawer and grant permissions for
  camera, microphone, and notifications. (Otherwise, it prompts the first time you stream.)
+ Open ATAK and load the plugin in Plugins if prompted.
+ Open the ICU NG panel: under the status it should say
  _"Streaming via ICU NG Capture · continues with screen off"_. If it says
  _"Streaming via plugin"_, ATAK has not found the app: reinstall it and restart ATAK.

#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("2.png", width: 95%)
][
  The panel is opened from the ATAK tools menu (_ICU NG_) or by long-pressing
  the on-map REC button.
]
]

#tak-slide[
= Streaming from the map: the REC button
#toolbox.side-by-side(columns: (1fr, 1fr, 5fr))[
  #image("1.png", width: 95%)
][
  #image("4b.png", width: 80%)
][
- *Tap*: starts or stops streaming with the saved settings, without opening the panel.
- *Press and release*: opens the panel.
- *Press and drag*: moves the button anywhere on the map. The position is
  remembered.

States:
- White ring: stopped.
- Amber ring: connecting (or reconnecting).
- Red ring with blinking dot: streaming.
- If it fails (misspelled URL, server down, credentials), a notice appears with
  the reason.
]
]

#tak-slide[
= The panel
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3.png", width: 100%)
][
- *Camera preview* (also while streaming). When not streaming it pauses after
  one minute to save battery; tap the image to resume.
- *Status* and active streamer (ICU NG Capture or the plugin).
- *Camera*: back, front, USB, or *Network (RTSP)*. Can be changed while streaming, without interruption.
- *Photo* (on the preview): puts the current frame on the map, as a marker at your position with the picture attached. Open the marker to see it or send it.
- *Quality*: resolution, fps, bitrate, microphone, recording.
- *Settings*: server connection and KLV.
- *Stream / Stop*.

Everything is saved immediately: the REC button streams with whatever the panel holds.
]
]

#tak-slide[
= Connection and KLV
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("3b.png", width: 100%)
][
The *Settings* button opens:
- Server *protocol and URL*: `rtsp://`, `rtsps://`, or `srt://`. With SRT selected, `udp://host:port` sends without a server, *unencrypted*.
- *QR*: reads the server URL from a QR code.
- *KLV*: sends telemetry with the video. Below it: classification, country (three letters, e.g. ESP) and a mission ID (left empty, it is your callsign and the UTC date, e.g. ALFA-1-20261031), which go in every packet.

_Back_ returns to the preview.
]
]

#tak-slide[
= Quality
#toolbox.side-by-side(columns: (5fr, 4fr))[
  #image("5.png", width: 100%)
][
The *Quality* button opens:
- *Resolution*: 480p, 720p, or 1080p.
- *FPS*: 15, 24, or 30.
- *Bitrate*: _Auto_ (based on resolution) or fixed, from 0.5 to 6 Mbps.
- *Adaptive bitrate*: if the network is constrained (VPN, mobile data), it lowers
  quality instead of cutting out, and raises it when conditions improve.
- *Microphone*: disabled sends silence.

Resolution and fps apply when streaming starts. Bitrate, adaptive bitrate, and microphone
change immediately, even while streaming.

*Low-bandwidth profile* sets 480p, 15 fps, 250 kbps and no audio in one tap, for weak radio or
satellite links (while streaming, only bitrate and audio change).
]
]

#tak-slide[
= With the screen off
#toolbox.side-by-side(columns: (1fr, 1fr))[
  #image("6.png", width: 100%)
][
While streaming, ICU NG Capture displays this persistent notification. Streaming continues:
- with the screen off or the device in your pocket,
- with another app in front,
- even if ATAK is closed (reopening it allows the plugin to resume control).

*Stop* in the notification halts streaming from anywhere.

If the server drops or network connectivity is lost, the app retries every few seconds and
automatically resumes streaming once connected.
]
]

#tak-slide[
= Video on the map and KLV telemetry
- While streaming (RTSP or SRT), other ATAK users see your video in their
  *Video* list, with your *callsign* as the name. RTSPS is not announced: ATAK
  does not support opening that type of link.
- A *cone* appears on your marker showing where the camera is pointing: as wide as
  its field of view and as long as the distance to the point it looks at. Other ATAK
  users see it too. Without KLV (USB camera or KLV off) it follows your direction
  of travel instead; with the front camera, it points backwards.
- *KLV (MISB ST 0601)*, more than twice per second: your position and altitude, camera
  pointing direction (heading and pitch, from device sensors), field of view,
  the ground target point and, when the camera looks down, the four corners of
  the frame on the ground. Compatible viewers (including ATAK itself) display
  this over the video and on the map, and can drape the video on the map.
- Over SRT the KLV travels inside the MPEG-TS, synchronised with the video (MISB ST 1402). Over RTSP/RTSPS it travels as a separate RTP track (RFC 6597).
- *Plain UDP* (`udp://`, unicast or multicast, `?ttl=` default 16) carries the same MPEG-TS as SRT, with no retransmission. Other ATAK users are offered the video only when the address is multicast.
- With a *USB camera* or the *network source*, KLV is not sent: camera orientation is unknown.
- *STANAG 4609*: the KLV carries the full MISB ST 0902 minimum metadata set, including the security marking (MISB ST 0102: classification and country), the mission ID and a stable identifier for the camera and the phone (MISB ST 1204), and every video frame carries its UTC time (MISB ST 0604), so receivers can match picture and telemetry.
]

#tak-slide[
= USB camera and QR configuration
#toolbox.side-by-side(columns: (1fr, 1fr))[
*USB camera (UVC)*

Connect the camera, select _USB_ in the panel, and stream. The first time, Android requests
permission for ICU NG Capture to use that camera. If connected after starting,
the image appears automatically upon plugging it in.

With *Stream when a USB camera is plugged in* (Tool Preferences → ICU NG, off by default), plugging the camera in starts the stream.
][
*Server QR code*

The *QR* button (in _Settings_) reads the server URL from a QR code (for example, generated
by the video server) and fills in protocol, URL, and, for SRT, the passphrase:

`rtsp://[user:password@]host:port/path`

`rtsps://[user:password@]host:port/path`

`srt://host:port?streamid=publish:path`

A "view" QR code (`read:`) works too: ICU NG always publishes.
]
]

#tak-slide[
= Network source (RTSP)
#toolbox.side-by-side(columns: (1fr, 1fr))[
*Another device's video*

Select _Network (RTSP)_ in the panel and type the address of an RTSP stream on
the local network, for example the WiFi live view of FPV goggles:

`rtsp://goggles.local:8554/hdzero`

ICU NG plays that stream and streams it to your server like a camera: the video
appears on your own marker and in the server's video list.
][
*Good to know*

- Easiest setup: the device joins the phone's own hotspot. The phone reaches
  it directly and keeps using mobile data for the server.
- If the source is not there yet or drops, ICU NG retries every few seconds.
- The plugin streams it itself, also with ICU NG Capture installed.
- No KLV: the position shown is the operator's.
]
]

#tak-slide[
= Recording, video feed manager and file configuration
- *Also record on the phone* (in _Quality_, only with ICU NG Capture installed):
  every stream is also saved in _Movies/ICU NG_, reachable over USB and from a file manager. The recording keeps
  going when the network drops: only the sending side reconnects. With _KLV metadata_ on, the file is an MPEG-TS
  (`.ts`) that carries the KLV, for STANAG 4609 tools and ATAK's video player; with it off, an MP4.
- *List in the TAK Server's Video Feed Manager* (in _Quality_, on by default):
  while you stream, your video appears in the server's video feed manager, so
  the command post sees every live feed in one place. When you stop it is marked
  inactive. TLS server connections only.
- *If the connection drops*, the plugin retries by itself (after 2, 4, 8, 16 s,
  then every 30 s) until you press _Stop_.
- *Configuration by `.pref` file*: every setting in the pane can be distributed
  with a `.pref` file (Import Manager, data package or MDM). It applies at once,
  with no ATAK restart. Template and keys in the repository: `docs/PREF_FILE.md`.
]

#tak-slide[
= Common issues
- *Panel shows "Streaming via plugin"*: ATAK cannot find ICU NG Capture. Install (or
  reinstall) it and restart ATAK.
- *"Could not open ICU NG Capture"*: the app has been uninstalled or is not responding.
  Open it once from the app drawer.
- *Stays amber*: the server is not responding and the plugin keeps retrying. Check the URL, network, or VPN.
- *"Authentication error"*: incorrect username or password in the URL.
- *"ICU NG Capture does not have camera permission"*: Android Settings → Apps → ICU NG Capture →
  Permissions.
- *No KLV on receiver*: verify that the KLV checkbox is checked, protocol is
  RTSP, RTSPS or SRT, and it is not a USB camera. It is not sent without GPS fix.

#toolbox.side-by-side(columns: (3fr, 2fr))[
  #image("7.png", width: 100%)
][
  This manual: Settings → Tool Preferences → Specific Tool Preferences → ICU NG.
]
]
