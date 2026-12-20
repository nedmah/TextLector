package com.nedmah.textlector.common.platform.tts.sample

import com.nedmah.textlector.common.platform.logging.CrashReporter
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionModeSpokenAudio
import platform.AVFAudio.setActive
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.dataWithBytes
import platform.darwin.NSObject

// Must be used from the main thread
@OptIn(ExperimentalForeignApi::class)
class IosVoiceSamplePlayer : VoiceSamplePlayer {

    private companion object {
        const val TAG = "VoiceSamplePlayer"
    }

    private val _playing = MutableStateFlow<PlayingSample?>(null)
    override val playing: StateFlow<PlayingSample?> = _playing.asStateFlow()

    private var player: AVAudioPlayer? = null

    // AVAudioPlayer keeps its delegate weakly
    private val finishDelegate = FinishDelegate { finished ->
        if (player === finished) stop()
    }

    override fun play(id: String, bytes: ByteArray) {
        stop()
        val audioPlayer = createPlayer(bytes) ?: return
        activateSession()
        audioPlayer.delegate = finishDelegate
        player = audioPlayer
        if (audioPlayer.play()) {
            _playing.value = PlayingSample(id, (audioPlayer.duration * 1000).toLong())
        } else {
            CrashReporter.log("Voice sample $id failed to start", TAG)
            stop()
        }
    }

    override fun stop() {
        val current = player
        player = null
        _playing.value = null
        current?.stop()
    }

    private fun createPlayer(bytes: ByteArray): AVAudioPlayer? = memScoped {
        val error = alloc<ObjCObjectVar<NSError?>>()
        val audioPlayer = AVAudioPlayer(data = bytes.toNSData(), error = error.ptr)
        error.value?.let {
            CrashReporter.log("Voice sample decode error: ${it.localizedDescription}", TAG)
            return@memScoped null
        }
        audioPlayer
    }

    // same category as reading, so samples play with the silent switch on
    private fun activateSession() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, mode = AVAudioSessionModeSpokenAudio, options = 0uL, error = null)
        session.setActive(true, null)
    }

    private fun ByteArray.toNSData(): NSData = usePinned {
        NSData.dataWithBytes(it.addressOf(0), size.toULong())
    }
}

private class FinishDelegate(
    private val onFinished: (AVAudioPlayer) -> Unit,
) : NSObject(), AVAudioPlayerDelegateProtocol {
    override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) {
        onFinished(player)
    }
}