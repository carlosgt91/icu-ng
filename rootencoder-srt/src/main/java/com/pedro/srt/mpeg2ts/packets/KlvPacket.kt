/*
 * ICU NG addition to RootEncoder's srt module (Apache-2.0, see NOTICE.md).
 */

package com.pedro.srt.mpeg2ts.packets

import com.pedro.srt.mpeg2ts.MpegTsPacket
import com.pedro.srt.mpeg2ts.MpegTsPacketizer
import com.pedro.srt.mpeg2ts.MpegType
import com.pedro.srt.mpeg2ts.Pes
import com.pedro.srt.mpeg2ts.PesType
import com.pedro.srt.mpeg2ts.psi.PsiManager
import com.pedro.srt.srt.packets.data.PacketPosition
import com.pedro.srt.utils.chunkPackets
import java.nio.ByteBuffer

/**
 * One KLV (MISB ST 0601) packet as a synchronous metadata PES: a single
 * Metadata AU Cell (ISO/IEC 13818-1 2.12.4) under the PTS of the video
 * frame it describes.
 */
class KlvPacket(
  private val psiManager: PsiManager,
  // MediaMTX (mediacommon) reads sequence_number as a fragment index inside one
  // PES and drops every cell that does not start at 0, so 255 of 256 packets
  // were lost when publishing. H.222.0 wants it to increment: the local
  // recording keeps doing that.
  private val restartSequence: Boolean = false
) {

  private var sequence = 0

  fun write(klv: ByteArray, timestampUs: Long, packetizer: MpegTsPacketizer, chunkSize: Int): List<MpegTsPacket> {
    val cell = ByteBuffer.allocate(5 + klv.size)
    cell.put(0x00) // metadata_service_id
    cell.put(if (restartSequence) 0.toByte() else (sequence++ and 0xFF).toByte())
    cell.put(0xDF.toByte()) // whole cell, random access, reserved bits
    cell.putShort(klv.size.toShort())
    cell.put(klv)
    cell.flip()
    val pes = Pes(psiManager.getKlvPid().toInt(), false, PesType.METADATA, timestampUs, cell, true)
    return packetizer.write(listOf(pes)).chunkPackets(chunkSize).map { buffer ->
      MpegTsPacket(buffer, MpegType.KLV, PacketPosition.SINGLE, isKey = false)
    }
  }
}
