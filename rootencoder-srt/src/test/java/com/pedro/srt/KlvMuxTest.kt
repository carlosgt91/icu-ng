/*
 * ICU NG: muxes video frames and a KLV packet through this module and checks
 * the MPEG-TS signalling MISB ST 1402 asks for.
 */

package com.pedro.srt

import com.pedro.common.frame.MediaFrame
import com.pedro.rtsp.rtsp.klv.FrameTiming
import com.pedro.srt.mpeg2ts.Codec
import com.pedro.srt.mpeg2ts.MpegTsPacket
import com.pedro.srt.mpeg2ts.MpegTsPacketizer
import com.pedro.srt.mpeg2ts.packets.H264Packet
import com.pedro.srt.mpeg2ts.packets.KlvPacket
import com.pedro.srt.mpeg2ts.psi.PsiManager
import com.pedro.srt.mpeg2ts.service.Mpeg2TsService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer

class KlvMuxTest {

  private fun nal(type: Int, size: Int) =
    byteArrayOf(0, 0, 0, 1, type.toByte()) + ByteArray(size) { 0x55 }

  private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }

  @Test
  fun muxesVideoAndSynchronousKlv() {
    val service = Mpeg2TsService()
    val psi = PsiManager(service)
    service.addTrack(Codec.AAC)
    service.addTrack(Codec.AVC)
    service.addTrack(Codec.KLV)
    service.generatePmt()
    psi.updateService(service)
    val packetizer = MpegTsPacketizer(psi)
    val klvPacket = KlvPacket(psi)
    val klv = byteArrayOf(0x06, 0x0E, 0x2B, 0x34) + ByteArray(300) { it.toByte() }

    FrameTiming.precisionTimeStamps = false
    val video = H264Packet(1316, psi)
    video.sendVideoInfo(ByteBuffer.wrap(nal(0x67, 8)), ByteBuffer.wrap(nal(0x68, 4)))
    val out = ArrayList<ByteArray>()
    fun add(packets: List<MpegTsPacket>) = packets.forEach { p ->
      p.buffer.toList().chunked(188).forEach { out += it.toByteArray() }
    }
    runBlocking {
      for (i in 0 until 30) {
        val ts = i * 33_333L
        val frame = nal(if (i == 0) 0x65 else 0x41, 2000)
        val info = MediaFrame.Info(0, frame.size, ts, i == 0, 0)
        video.createAndSendPacket(MediaFrame(ByteBuffer.wrap(frame), info, MediaFrame.Type.VIDEO)) { packets ->
          add(psi.checkSendInfo(i == 0, packetizer, 7, ts))
          add(packets)
          if (i % 15 == 0) add(klvPacket.write(klv, ts, packetizer, 7))
        }
      }
    }

    out.forEach { assertEquals(188, it.size); assertEquals(0x47, it[0].toInt()) }
    fun pid(p: ByteArray) = ((p[1].toInt() and 0x1F) shl 8) or (p[2].toInt() and 0xFF)

    // the continuity counter of every PID advances one by one
    out.groupBy { pid(it) }.values.forEach { packets ->
      packets.zipWithNext { a, b -> assertEquals((a[3] + 1) and 0xF, b[3].toInt() and 0xF) }
    }

    // PMT: stream_type 0x15 with metadata and metadata_std descriptors
    val pmt = hex(out.first { pid(it) == service.pmt!!.pid })
    assertTrue(pmt, pmt.contains("26090100ff4b4c5641000f2709c001c4c00004c00000"))
    assertTrue(pmt, pmt.contains("15e0%02xf016".format(psi.getKlvPid().toInt())))

    // PCR only on the video PID, the program's clock
    val pcrPids = out.filter { it[3].toInt() and 0x20 != 0 && it[4].toInt() != 0 && it[5].toInt() and 0x10 != 0 }
      .map { pid(it) }.toSet()
    assertEquals(setOf(psi.getVideoPid().toInt()), pcrPids)

    // one Metadata AU Cell per PES: service 0, sequence, 0xDF, length, KLV
    val klvStarts = out.filter { pid(it) == psi.getKlvPid().toInt() && it[1].toInt() and 0x40 != 0 }
    assertEquals(2, klvStarts.size)
    klvStarts.forEachIndexed { n, p ->
      val h = hex(p)
      assertTrue(h, h.contains("000001fc"))
      assertTrue(h, h.contains("00%02xdf%04x060e2b34".format(n, klv.size)))
    }

    // for tools/klv-check/validate-stream.sh --file
    System.getProperty("icung.muxOut")?.let { path ->
      File(path).outputStream().use { s -> out.forEach { s.write(it) } }
    }
  }
}
