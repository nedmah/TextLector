package com.nedmah.textlector.common.platform.tts.sample

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.common.platform.tts.engine.DesktopAudioPlayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

class DesktopVoiceSamplePlayer : VoiceSamplePlayer {

    private val _playing = MutableStateFlow<PlayingSample?>(null)
    override val playing: StateFlow<PlayingSample?> = _playing.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val audioPlayer = DesktopAudioPlayer()
    // a finished sample clears playingId only if nothing newer started since
    private val generation = AtomicInteger()

    override fun play(id: String, bytes: ByteArray) {
        stop()
        val playGeneration = generation.incrementAndGet()
        scope.launch {
            try {
                val wav = decodeMp3ToWav(bytes)
                if (generation.get() != playGeneration) return@launch
                _playing.value = PlayingSample(id, wav.durationMs)
                audioPlayer.play(wav.bytes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                CrashReporter.recordException(e, "Voice sample $id failed to play")
            } finally {
                if (generation.get() == playGeneration) _playing.value = null
            }
        }
    }

    override fun stop() {
        generation.incrementAndGet()
        _playing.value = null
        audioPlayer.stop()
    }
}