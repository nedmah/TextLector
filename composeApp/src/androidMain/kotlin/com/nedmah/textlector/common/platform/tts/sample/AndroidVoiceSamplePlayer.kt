package com.nedmah.textlector.common.platform.tts.sample

import android.media.AudioAttributes
import android.media.MediaDataSource
import android.media.MediaPlayer
import com.nedmah.textlector.common.platform.logging.CrashReporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Only on the main thread bc MediaPlayer delivers its callbacks to the looper it was created on
class AndroidVoiceSamplePlayer : VoiceSamplePlayer {

    private companion object {
        const val TAG = "VoiceSamplePlayer"
    }

    private val _playing = MutableStateFlow<PlayingSample?>(null)
    override val playing: StateFlow<PlayingSample?> = _playing.asStateFlow()

    private var player: MediaPlayer? = null

    override fun play(id: String, bytes: ByteArray) {
        stop()
        val mediaPlayer = createPlayer(id, bytes)
        player = mediaPlayer
        try {
            mediaPlayer.prepareAsync()
        } catch (e: IllegalStateException) {
            CrashReporter.recordException(e, "Voice sample $id failed to prepare")
            stop()
        }
    }

    override fun stop() {
        val current = player
        player = null
        _playing.value = null
        current?.release()
    }

    private fun createPlayer(id: String, bytes: ByteArray) = MediaPlayer().apply {
        setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        setDataSource(ByteArrayMediaDataSource(bytes))
        setOnPreparedListener {
            if (player !== it) return@setOnPreparedListener
            it.start()
            _playing.value = PlayingSample(id, it.duration.toLong().coerceAtLeast(0))
        }
        setOnCompletionListener { stopIfCurrent(it) }
        setOnErrorListener { mediaPlayer, what, extra ->
            CrashReporter.log("Voice sample playback error what=$what extra=$extra", TAG)
            if (player === mediaPlayer) stop()
            true
        }
    }

    private fun stopIfCurrent(mediaPlayer: MediaPlayer) {
        if (player === mediaPlayer) stop()
    }

    private class ByteArrayMediaDataSource(private val data: ByteArray) : MediaDataSource() {
        override fun getSize(): Long = data.size.toLong()

        override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
            if (position >= data.size) return -1
            val count = minOf(size.toLong(), data.size - position).toInt()
            System.arraycopy(data, position.toInt(), buffer, offset, count)
            return count
        }

        override fun close() = Unit
    }
}