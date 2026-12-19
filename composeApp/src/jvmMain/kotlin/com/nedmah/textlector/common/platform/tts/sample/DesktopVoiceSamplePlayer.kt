package com.nedmah.textlector.common.platform.tts.sample

import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.common.platform.tts.DesktopAudioPlayer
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

    private val _playingId = MutableStateFlow<String?>(null)
    override val playingId: StateFlow<String?> = _playingId.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val audioPlayer = DesktopAudioPlayer()
    // a finished sample clears playingId only if nothing newer started since
    private val generation = AtomicInteger()

    override fun play(id: String, bytes: ByteArray) {
        stop()
        val playGeneration = generation.incrementAndGet()
        _playingId.value = id
        scope.launch {
            try {
                audioPlayer.play(decodeMp3ToWav(bytes))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                CrashReporter.recordException(e, "Voice sample $id failed to play")
            } finally {
                if (generation.get() == playGeneration) _playingId.value = null
            }
        }
    }

    override fun stop() {
        generation.incrementAndGet()
        _playingId.value = null
        audioPlayer.stop()
    }
}