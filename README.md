<div align="center">

# ATAK Plugin — ICU NG (Next Generation)

[![ATAK-CIV](https://img.shields.io/badge/ATAK--CIV-5.8%20%7C%205.9-blue.svg)](https://tak.gov)
[![Standards](https://img.shields.io/badge/Standards-MISB%20ST%200601%20%7C%20ST%200902%20%7C%20STANAG%204609-success.svg)](https://gwg.nga.mil/)
[![Protocols](https://img.shields.io/badge/Protocols-RTSP%20%7C%20RTSPS%20%7C%20SRT-orange.svg)](#protocols-and-security)
[![Release](https://img.shields.io/badge/Release-v1.2.11-brightgreen.svg)](https://github.com/carlosgt91/icu-ng/releases/tag/v1.2.11)
[![License](https://img.shields.io/badge/License-Apache%202.0-lightgrey.svg)](LICENSE)

**Professional, low-latency tactical video streaming plugin for ATAK-CIV.**  
*Native camera broadcast with STANAG 4609 / MISB KLV metadata, dynamic SA sensor FOV footprint, and background capture support.*

---

[English](README.md) • [Español](README.es.md) • [Deutsch](README.de.md) • [Українська](README.uk.md) • [Français](README.fr.md) • [Português](README.pt.md)

</div>

---

## 📌 Overview

**ICU NG** is a modern, drop-in replacement for the legacy *TAK ICU* utility, living directly inside ATAK as a first-class plugin. It allows an operator on the ground to broadcast real-time video and audio from internal device cameras (back/front) or external USB (UVC) feeds directly to **RTSP, RTSPS (TLS), or SRT** video servers.

Streams are tagged with the operator's callsign and automatically announced via ATAK's native Video Connection Manager (`<__video>` CoT). The active camera footprint is dynamically drawn on team members' maps, complete with real-time sensor FOV cones and video corner projection.

```
       [ Device Camera / USB UVC ]
                   │
                   ▼
       ┌───────────────────────┐
       │     ICU NG Plugin     │ ◄─── Telemetry (Rotation Vector, GPS, Terrain)
       │ (or Capture Companion)│ ───► MISB ST 0601 / ST 0902 KLV Injection (2+ Hz)
       └───────────────────────┘
                   │
    ┌──────────────┴──────────────┐
    ▼ (RTSP / RTSPS / SRT)        ▼ (CoT Video Announcement)
┌───────────────────────┐   ┌───────────────────────┐
│ MediaMTX / Restreamer │   │      TAK Server       │
└───────────────────────┘   └───────────────────────┘
            │                           │
            └──────────────┬────────────┘
                           ▼
              [ Remote ATAK Clients / TOC ]
           (Streams with Draped Map Footprint)
```

---

## 🚀 Downloads (Latest Release: v1.2.11)

Pre-built APKs are available under [GitHub Releases](https://github.com/carlosgt91/icu-ng/releases/tag/v1.2.11):

| Package | File | Description |
| :--- | :--- | :--- |
| **ATAK Plugin** | [ATAK-Plugin-IcuNg-1.2.11--5.9.0-civ-release.apk](https://github.com/carlosgt91/icu-ng/releases/download/v1.2.11/ATAK-Plugin-IcuNg-1.2.11--5.9.0-civ-release.apk) | Native plugin package for **ATAK-CIV 5.9** |
| **ATAK Plugin** | [ATAK-Plugin-IcuNg-1.2.11--5.8.0-civ-release.apk](https://github.com/carlosgt91/icu-ng/releases/download/v1.2.11/ATAK-Plugin-IcuNg-1.2.11--5.8.0-civ-release.apk) | Native plugin package for **ATAK-CIV 5.8** |
| **Companion App** | [ICU-NG-Capture-1.2.11-release.apk](https://github.com/carlosgt91/icu-ng/releases/download/v1.2.11/ICU-NG-Capture-1.2.11-release.apk) | Standalone background service for screen-off streaming |
| **User guide (PDF)** | [EN](https://github.com/carlosgt91/icu-ng/releases/download/v1.2.11/ICU-NG-1.2.11-guide_en.pdf) · [ES](https://github.com/carlosgt91/icu-ng/releases/download/v1.2.11/ICU-NG-1.2.11-guide_es.pdf) · [DE](https://github.com/carlosgt91/icu-ng/releases/download/v1.2.11/ICU-NG-1.2.11-guide_de.pdf) · [FR](https://github.com/carlosgt91/icu-ng/releases/download/v1.2.11/ICU-NG-1.2.11-guide_fr.pdf) · [PT](https://github.com/carlosgt91/icu-ng/releases/download/v1.2.11/ICU-NG-1.2.11-guide_pt.pdf) · [UK](https://github.com/carlosgt91/icu-ng/releases/download/v1.2.11/ICU-NG-1.2.11-guide_uk.pdf) | The same manual the plugin carries |

### SHA-256 Checksums

```text
9affa5dba32ea80dbab1da6c316b0de8241ffd06ebcd91a116e5512e3e7c7864  ATAK-Plugin-IcuNg-1.2.11--5.9.0-civ-release.apk
f0cb5d23cb8cf5133d1281081ba879cb171171fe86ff4d20a6d0d9eade51e3d5  ATAK-Plugin-IcuNg-1.2.11--5.8.0-civ-release.apk
a95a23ae7f92c495b4e64932eb75d8a39076fbf387d031287469c072a687d3db  ICU-NG-Capture-1.2.11-release.apk
```

> Choose the file for your ATAK version: each one loads only in the version it is built for.

---

## 🎯 Key Capabilities

### 1. Zero-Friction Tactical UI
* **On-Map REC Button:** Tap to start/stop broadcasting using saved presets. Long-press to open the quick settings overlay; drag to move it anywhere on the map.
* **Radial Menu Integration:** Start and monitor live streams directly from the operator's self-marker radial menu.
* **QR Code Configuration:** Instantly provision stream URLs, credentials, and SRT passphrases via camera QR scans.

### 2. NATO / STANAG 4609 & MISB KLV Compliance
* **Over SRT:** an MPEG-TS with synchronous KLV (MISB ST 1402), ST 0604 time stamps and MPEG-2 AAC, checked with the open-source [stanag4609](https://pypi.org/project/stanag4609/) verifier (`tools/klv-check/`). Not formally certified.
* **Over plain UDP** (next version, `udp://host:port` with SRT selected, unicast or multicast): the same MPEG-TS, sent directly by the phone with no server. Unencrypted: only for networks that are already protected.
* **Over RTSP/RTSPS:** the KLV is a separate RTP track (RFC 6597), not MPEG-TS; what a video server remuxes from it is not ST 1402 conformant. Use SRT where STANAG 4609 matters.
* **MISB ST 0601 & ST 0902:** KLV metadata packets more than twice per second:
  * Platform Position & Ellipsoid Altitude (Tags 13, 14, 15).
  * Camera Azimuth, Elevation, and Relative Roll (Tags 5, 6, 7, 20).
  * Horizontal Field of View (Tag 16) & Target Width (Tag 22).
  * Terrain-Projected Frame Center and Corner Ground Coordinates (Tags 23–26).
  * Security Local Set (MISB ST 0102, Tag 48) & Default Mission ID (Tag 3).
  * MIIS Core Identifier (MISB ST 1204, Tag 94) with stable UUID v5 for sensor/platform tracking.
* **MISB ST 0604 Precision Time Stamps:** Injected as SEI headers on every H.264/H.265 frame.
* **Video Drape / Terrain Mapping:** Receiving systems can project the live camera perspective directly onto ATAK elevation maps.

### 3. Dynamic Sensor FOV Footprint
* Unlike legacy plugins that render static circular cones based on GPS heading, ICU NG computes the **true camera orientation vector**.
* Injects real-time `<sensor>` FOV geometry into Cursor on Target (`REPORT_LOCATION`), showing team members the exact viewing frustum and ground intersection.

### 4. Background & Screen-Off Streaming
* In Android, background camera access is revoked when the display turns off.
* ICU NG bridges seamlessly with **ICU NG Capture**, a dedicated companion service (`capture/`) holding a compliant `camera|microphone` foreground service.
* Keep streaming while the screen is locked, preserving battery life and operational discipline during covert operations.

### 5. Multi-Protocol & High-Performance Encoding
* Protocols supported: **RTSP** (RFC 2326), **RTSPS** (TLS encrypted), and **SRT** (Secure Reliable Transport with AES encryption and passphrase); plain MPEG-TS over **UDP** in the next version.
* **Geotagged snapshot** (next version): one tap puts the current frame on the map as a marker with the picture.
* Codecs: **H.264 (AVC) Main Profile** and **H.265 (HEVC)**.
* Constant Frame Rate (CFR) clock generator and configurable adaptive bitrate.
* Full compatibility with internal lenses and external **USB UVC / OTG** bodycams or scope optics.
* **Network source (RTSP)**: restream another device's RTSP feed on the local network (e.g. the WiFi live view of FPV goggles) as if it were a camera.


---

## 🔒 Security & ATO (Authority to Operate)

Designed from the ground up for strict military and enterprise IT environments:

| Protocol | Default Port | Direction | Encryption / Transport | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| **RTSP** | `8554` | Outbound only | Clear TCP | Legacy video ingest |
| **RTSPS** | `8555` | Outbound only | TLS over TCP | Secure enterprise streaming |
| **SRT** | `8890` | Outbound only | UDP / AES-128/256 | Resilient, low-latency delivery |
| **UDP** (next version) | chosen by user | Outbound only | **None** | Direct MPEG-TS on protected networks, multicast |

* **Zero Inbound Ports:** No listening sockets or open network attack vectors on the mobile EUD.
* **Zero Telemetry / Air-Gapped:** Zero cloud dependencies, zero external tracking, zero unauthorized network calls.
* **Local IPC Security:** Communication between the plugin and the companion app is locked strictly to ATAK signature/package permissions via AIDL.

---

## 🗺️ Roadmap

Next planned items (order may change with feedback):

- **Low-bandwidth profile:** one-tap preset (low resolution and frame rate, no audio) for weak radio or satellite links.

### 💬 Feedback welcome

Bug reports, field experience and suggestions are very welcome. Please open an [issue](https://github.com/carlosgt91/icu-ng/issues): include the device model, ATAK version and ICU NG version.

---

## 🛠️ Building & Development

### Prerequisites
* Java 17 (OpenJDK / Temurin)
* Android SDK (API 34–36, Build Tools 34.0.0+)
* ATAK-CIV SDK (5.8 / 5.9)

### Compilation
1. Define your SDK location in `local.properties`:
   ```properties
   sdk.path=/path/to/ATAK-CIV-5.9.0.3
   ```
2. Build debug and release APKs:
   ```bash
   ./gradlew assembleCivDebug
   ./gradlew assembleCivRelease
   ```
   *(To build the companion app: `./gradlew :capture:assembleRelease`)*.

---

## 📄 License & Attributions

* Licensed under the **[Apache License 2.0](LICENSE)**.
* Streaming pipeline powered by modified [RootEncoder](https://github.com/pedroSG94/RootEncoder) (Apache-2.0) with custom KLV carriage: RFC 6597 over RTSP (`rootencoder-rtsp/`) and MISB ST 1402 inside the SRT MPEG-TS (`rootencoder-srt/`).
* USB Camera support via [UVCAndroid](https://github.com/herohan/UVCAndroid) (Apache-2.0).
* Network source via [AndroidX Media3](https://github.com/androidx/media) (Apache-2.0).
* QR decoding via [ZXing](https://github.com/zxing/zxing) (Apache-2.0).

---

<div align="center">
  <sub>Maintained by <b><a href="https://github.com/carlosgt91">carlosgt91</a></b> • Verified for ATAK-CIV Ecosystem</sub>
</div>
