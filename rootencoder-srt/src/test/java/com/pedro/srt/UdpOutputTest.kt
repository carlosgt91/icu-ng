/*
 * ICU NG: the udp:// path of CommandsManager, the MPEG-TS as plain datagrams.
 */

package com.pedro.srt

import com.pedro.srt.mpeg2ts.MpegTsPacket
import com.pedro.srt.mpeg2ts.MpegType
import com.pedro.srt.srt.CommandsManager
import com.pedro.srt.srt.packets.data.PacketPosition
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

class UdpOutputTest {

  @Test
  fun sendsTheTsPacketsAsTheyAreAndStopsWhenClosed() {
    val receiver = DatagramSocket(0, InetAddress.getByName("127.0.0.1"))
    receiver.soTimeout = 500
    val manager = CommandsManager()
    val ts = ByteArray(7 * 188) { if (it % 188 == 0) 0x47 else it.toByte() }
    val packet = MpegTsPacket(ts, MpegType.VIDEO, PacketPosition.SINGLE, isKey = true)
    val got = DatagramPacket(ByteArray(2048), 2048)
    receiver.use {
      manager.openUdp("127.0.0.1", receiver.localPort, 16)
      assertEquals(ts.size, runBlocking { manager.writeData(packet, null) })
      receiver.receive(got)
      assertArrayEquals(ts, got.data.copyOf(got.length))

      manager.closeUdp()
      runBlocking { manager.writeData(packet, null) }
      val silent = runCatching { receiver.receive(got) }.isFailure
      assertEquals(true, silent)
    }
  }
}
