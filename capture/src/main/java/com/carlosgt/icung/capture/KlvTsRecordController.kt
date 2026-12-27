/*
 * Follows RootEncoder 2.8.1's Mpeg2TsMuxerRecordController (pedroSG94,
 * Apache-2.0), adding the KLV stream it does not have.
 */
package com.carlosgt.icung.capture

import android.media.MediaFormat
import com.pedro.common.AudioCodec
import com.pedro.common.VideoCodec
import com.pedro.common.frame.MediaFrame
import com.pedro.library.base.recording.AsyncBaseRecordController
import com.pedro.library.base.recording.RecordController
import com.pedro.srt.mpeg2ts.Codec
import com.pedro.srt.mpeg2ts.MpegTsPacket
import com.pedro.srt.mpeg2ts.MpegTsPacketizer
import com.pedro.srt.mpeg2ts.packets.AacPacket
import com.pedro.srt.mpeg2ts.packets.BasePacket
import com.pedro.srt.mpeg2ts.packets.H264Packet
import com.pedro.srt.mpeg2ts.packets.H265Packet
import com.pedro.srt.mpeg2ts.packets.KlvPacket
import com.pedro.srt.mpeg2ts.psi.PsiManager
import com.pedro.srt.mpeg2ts.service.Mpeg2TsService
import com.pedro.srt.utils.chunkPackets
import com.pedro.srt.utils.toCodec
import java.io.BufferedOutputStream
import java.io.FileDescriptor
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.concurrent.atomic.AtomicReference

/**
 * Records the stream to an MPEG-TS file with the MISB ST 0601 KLV in it
 * (synchronous metadata, ST 1402), laid out as the SRT stream is: what
 * STANAG 4609 analysis tools read. MP4 has no standard place for KLV.
 *
 * AAC or no audio; H.264 or H.265.
 */
class KlvTsRecordController : AsyncBaseRecordController() {

    private val service = Mpeg2TsService()
    private val psiManager = PsiManager(service).apply {
        upgradePatVersion()
        upgradeSdtVersion()
    }
    private val packetizer = MpegTsPacketizer(psiManager)
    private val klvPacket = KlvPacket(psiManager)
    private val pendingKlv = AtomicReference<ByteArray?>()
    private val chunkSize = LIMIT / MpegTsPacketizer.packetSize
    private var videoPacket: BasePacket = H264Packet(LIMIT, psiManager)
    private val audioPacket = AacPacket(LIMIT, psiManager)
    private var output: OutputStream? = null
    private var videoReady = false
    private var audioReady = false
    @Volatile private var videoFormat: MediaFormat? = null
    @Volatile private var audioFormat: MediaFormat? = null
    // The writer runs before open() has finished: it waits for this.
    @Volatile private var opened = false
    private var lastVideoUs = -1L

    /** The latest KLV packet: written with the next video frame. Any thread. */
    fun klv(packet: ByteArray) {
        if (packet.size in 1..60000) pendingKlv.set(packet)
    }

    override fun startRecordImp(path: String, listener: RecordController.Listener?,
                                tracks: RecordController.RecordTracks) {
        open(FileOutputStream(path), tracks)
    }

    override fun startRecordImp(fd: FileDescriptor, listener: RecordController.Listener?,
                                tracks: RecordController.RecordTracks) {
        open(FileOutputStream(fd), tracks)
    }

    private fun open(file: FileOutputStream, tracks: RecordController.RecordTracks) {
        output = BufferedOutputStream(file, 256 * 1024)
        videoPacket = when (getVideoCodec()) {
            VideoCodec.H264 -> H264Packet(LIMIT, psiManager)
            VideoCodec.H265 -> H265Packet(LIMIT, psiManager)
            else -> throw IOException("unsupported video codec ${getVideoCodec()}")
        }
        videoReady = false
        audioReady = false
        lastVideoUs = -1
        pendingKlv.set(null)
        service.clear()
        if (tracks != RecordController.RecordTracks.VIDEO && getAudioCodec() != AudioCodec.OPUS
            && getAudioCodec() != AudioCodec.G711) {
            service.addTrack(getAudioCodec().toCodec())
        }
        service.addTrack(getVideoCodec().toCodec())
        service.addTrack(Codec.KLV)
        service.generatePmt()
        psiManager.updateService(service)
        val psi = listOfNotNull(psiManager.getPat(), psiManager.getPmt(), psiManager.getSdt())
        packetizer.write(psi).forEach { output?.write(it) }
        opened = true
    }

    override fun stopRecordImp() {
        opened = false
        psiManager.reset()
        packetizer.reset()
        videoPacket.reset(false)
        audioPacket.reset(false)
        try {
            output?.close()
        } finally {
            output = null
        }
    }

    override suspend fun onWriteFrame(frame: MediaFrame) {
        if (!opened) return
        val video = frame.type == MediaFrame.Type.VIDEO
        var info = frame.info
        if (video && recordStatus == RecordController.Status.STARTED) {
            if (!info.isKeyFrame && !isKeyFrame(frame.data)) return
            if (!videoReady) applyVideoFormat()
            if (!videoReady) {
                requestKeyFrame()
                return
            }
            // The packetizer adds SPS and PPS to what is marked as a key frame.
            info = info.copy(isKeyFrame = true)
            recordStatus = RecordController.Status.RECORDING
            listener?.onStatusChange(recordStatus)
        }
        if (recordStatus != RecordController.Status.RECORDING) return
        val packet = if (video) videoPacket else {
            if (psiManager.getAudioPid() == 0.toShort()) return
            if (!audioReady) applyAudioFormat()
            if (!audioReady) return
            audioPacket
        }
        if (video) {
            // The first frames can come with the same time, and STANAG 4609
            // wants every picture's time stamp to move forward.
            if (info.timestamp <= lastVideoUs) info = info.copy(timestamp = lastVideoUs + 1000)
            lastVideoUs = info.timestamp
        }
        packet.createAndSendPacket(MediaFrame(frame.data, info, frame.type)) { packets ->
            write(psiManager.checkSendInfo(packets[0].isKey, packetizer, chunkSize, info.timestamp))
            write(packets)
            if (video) pendingKlv.getAndSet(null)?.let {
                write(klvPacket.write(it, info.timestamp, packetizer, chunkSize))
            }
        }
    }

    private fun write(packets: List<MpegTsPacket>) {
        packets.forEach { output?.write(it.buffer) }
    }

    private fun requestKeyFrame() {
        myRequestKeyFrame?.onRequestKeyFrame()
    }

    // The encoder threads can report their formats before, during or after
    // startRecord: they are only kept here, and applied by the writer.
    override fun setVideoFormat(format: MediaFormat) {
        videoFormat = format
    }

    override fun setAudioFormat(format: MediaFormat) {
        audioFormat = format
    }

    override fun resetFormats() {
        videoFormat = null
        audioFormat = null
    }

    private fun applyVideoFormat() {
        val format = videoFormat ?: return
        val first = format.getByteBuffer("csd-0")?.duplicate() ?: return
        val packet = videoPacket
        if (packet is H264Packet) {
            val pps = format.getByteBuffer("csd-1")?.duplicate() ?: return
            packet.sendVideoInfo(first, pps)
            videoReady = true
        } else if (packet is H265Packet) {
            val sets = com.pedro.encoder.video.VideoEncoderHelper.extractVpsSpsPpsFromH265(first)
            if (sets.size != 3) return
            packet.sendVideoInfo(sets[1], sets[2], sets[0])
            videoReady = true
        }
    }

    private fun applyAudioFormat() {
        val format = audioFormat ?: return
        audioPacket.sendAudioInfo(format.getInteger(MediaFormat.KEY_SAMPLE_RATE),
            format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) > 1, getAudioCodec())
        audioReady = true
    }

    private companion object {
        const val LIMIT = 7 * 188
    }
}
