package com.nedmah.textlector.common.platform.tts.engine

import android.media.AudioTrack
import com.nedmah.textlector.common.platform.logging.CrashReporter

/** Engine's current AudioTrack. Replaced on the audio thread, paused from the main thread */
class AudioTrackHolder {
    private val lock = Any()
    private var track: AudioTrack? = null

    fun replace(newTrack: AudioTrack) {
        synchronized(lock) {
            track?.release()
            track = newTrack
        }
    }

    fun pause() {
        synchronized(lock) {
            val current = track ?: return
            if (current.state != AudioTrack.STATE_INITIALIZED) return
            try {
                current.pause()
                current.flush()
            } catch (e: IllegalStateException) {
                CrashReporter.recordException(e, "AudioTrack pause failed")
            }
        }
    }

    fun release() {
        synchronized(lock) {
            track?.release()
            track = null
        }
    }

}