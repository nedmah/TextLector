package com.nedmah.textlector.common.platform.playback

import android.content.Context
import android.os.PowerManager

/** Keeps the CPU awake while reading */
internal class PlaybackWakeLock(context: Context) {

    private val wakeLock: PowerManager.WakeLock =
        (context.getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TextLector:playback")
            .apply { setReferenceCounted(false) }

    fun update(isPlaying: Boolean) {
        if (isPlaying) {
            wakeLock.acquire(TIMEOUT_MS)
        } else if (wakeLock.isHeld) {
            wakeLock.release()
        }
    }

    fun release() {
        if (wakeLock.isHeld) wakeLock.release()
    }

    private companion object {
        const val TIMEOUT_MS = 30 * 60 * 1000L
    }
}