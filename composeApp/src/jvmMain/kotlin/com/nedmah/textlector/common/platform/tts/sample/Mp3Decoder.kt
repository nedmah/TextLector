package com.nedmah.textlector.common.platform.tts.sample

import javazoom.jl.decoder.Bitstream
import javazoom.jl.decoder.Decoder
import javazoom.jl.decoder.SampleBuffer
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val WAV_HEADER_SIZE = 44
private const val BYTES_PER_SAMPLE = 2

internal class DecodedWav(val bytes: ByteArray, val durationMs: Long)

/** decode an MP3 into a 16-bit PCM WAV that javax.sound can play */
internal fun decodeMp3ToWav(mp3: ByteArray): DecodedWav {
    val bitstream = Bitstream(ByteArrayInputStream(mp3))
    val decoder = Decoder()
    val pcm = ByteArrayOutputStream()
    var sampleRate = 0
    var channels = 1
    try {
        while (true) {
            val header = bitstream.readFrame() ?: break
            val frame = decoder.decodeFrame(header, bitstream) as SampleBuffer
            sampleRate = frame.sampleFrequency
            channels = frame.channelCount
            pcm.writeLittleEndian(frame.buffer, frame.bufferLength)
            bitstream.closeFrame()
        }
    } finally {
        bitstream.close()
    }
    check(sampleRate > 0) { "No MP3 frames found" }
    val bytesPerSecond = sampleRate * channels * BYTES_PER_SAMPLE
    return DecodedWav(
        bytes = wavHeader(pcm.size(), sampleRate, channels) + pcm.toByteArray(),
        durationMs = pcm.size() * 1000L / bytesPerSecond,
    )
}

private fun ByteArrayOutputStream.writeLittleEndian(samples: ShortArray, count: Int) {
    for (i in 0 until count) {
        val sample = samples[i].toInt()
        write(sample and 0xFF)
        write((sample shr 8) and 0xFF)
    }
}

private fun wavHeader(dataSize: Int, sampleRate: Int, channels: Int): ByteArray {
    val bitsPerSample = 16
    val blockAlign = channels * bitsPerSample / 8
    return ByteBuffer.allocate(WAV_HEADER_SIZE).order(ByteOrder.LITTLE_ENDIAN).apply {
        put("RIFF".encodeToByteArray())
        putInt(WAV_HEADER_SIZE - 8 + dataSize)
        put("WAVE".encodeToByteArray())
        put("fmt ".encodeToByteArray())
        putInt(16)
        putShort(1) // PCM
        putShort(channels.toShort())
        putInt(sampleRate)
        putInt(sampleRate * blockAlign)
        putShort(blockAlign.toShort())
        putShort(bitsPerSample.toShort())
        put("data".encodeToByteArray())
        putInt(dataSize)
    }.array()
}