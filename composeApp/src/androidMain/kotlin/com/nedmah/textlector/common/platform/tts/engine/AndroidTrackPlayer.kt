package com.nedmah.textlector.common.platform.tts.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack

private const val WavHeaderSize = 44
private const val SampleRateOffset = 24

/** Plays mono PCM16 WAV made by [WavCodec], without converting/copying the samples */
object AndroidTrackPlayer {

    fun play(wav: ByteArray, trackRef: (AudioTrack) -> Unit) {
        if (wav.size <= WavHeaderSize) return

        val sampleRate = wavSampleRate(wav)
        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val track = buildTrack(sampleRate, bufferSize)

        trackRef(track)
        track.play()
        writeSamples(track, wav, chunkSize = bufferSize)

        // wait until it finishes
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
    }

    fun stop(track: AudioTrack?) {
        track?.apply {
            pause()
            flush()
        }
    }

    // writes by chunks: if stop() is called, the loop ends
    private fun writeSamples(track: AudioTrack, wav: ByteArray, chunkSize: Int) {
        var offset = WavHeaderSize
        while (offset < wav.size && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
            val size = minOf(chunkSize, wav.size - offset)
            val written = track.write(wav, offset, size, AudioTrack.WRITE_BLOCKING)
            if (written <= 0) return // stopped or failed
            offset += written
        }
    }

    private fun buildTrack(sampleRate: Int, bufferSize: Int): AudioTrack =
        AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

    private fun wavSampleRate(wav: ByteArray): Int =
        (0..3).fold(0) { rate, i ->
            rate or ((wav[SampleRateOffset + i].toInt() and 0xFF) shl (8 * i))
        }
}