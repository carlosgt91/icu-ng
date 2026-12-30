# rootencoder-srt

Source copied from [RootEncoder](https://github.com/pedroSG94/RootEncoder)
2.8.2, module `srt`, Copyright (C) pedroSG94, licensed under the Apache
License 2.0 (`LICENSE.txt`).

Modified for ICU NG so the MPEG-TS sent over SRT carries MISB ST 0601 KLV
as a synchronous metadata stream (MISB ST 1402):

- `mpeg2ts/packets/KlvPacket.kt` (new): one Metadata AU Cell per PES,
  stream_id 0xFC, under the PTS of its video frame.
- `mpeg2ts/Codec.kt`, `MpegType.kt`, `psi/Pmt.kt`, `psi/PsiManager.kt`,
  `service/Mpeg2TsService.kt`: the metadata stream (stream_type 0x15) with
  its metadata and metadata_std descriptors.
- `srt/SrtSender.kt`: sends the KLV after the video frame it describes.
- `mpeg2ts/Pes.kt`, `MpegTsPacketizer.kt`: continuity counter per PID (was
  shared by audio and video); PCR only on the PCR PID, on the same clock as
  the PTS, with presentation 400 ms after it.
- `mpeg2ts/packets/H264Packet.kt`, `H265Packet.kt`: MISB ST 0604 Precision
  Time Stamp SEI in every frame when `FrameTiming.precisionTimeStamps` is set.
- `mpeg2ts/packets/AacPacket.kt`: ADTS headers marked MPEG-2 (MISB ST 1001).
- `srt/SrtClient.kt`: one field assignment in the connect coroutine moved
  into a private setter (no behaviour change).
- `srt/SrtClient.kt`, `srt/CommandsManager.kt`: a `udp://host:port` URL sends
  the MPEG-TS as plain UDP datagrams (unicast or multicast, `?ttl=`, default
  16), without SRT: no handshake, retransmission or encryption.
