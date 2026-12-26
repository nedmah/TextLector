package com.nedmah.textlector.common.playback

import com.nedmah.textlector.domain.model.document.Document

data class PlaybackState(
    val document: Document? = null,
    val paragraphCount: Int = 0,
    val currentParagraphIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val isBuffering: Boolean = false, // generating audio
    val playbackSpeed: Float = 1f,
    val sleepTimer: SleepTimer = SleepTimer.Off,
) {
    val lastIndex: Int
        get() = paragraphCount - 1

    val progress: Float
        get() = if (paragraphCount <= 1) 0f else currentParagraphIndex.toFloat() / lastIndex


    val elapsedMinutes: Float
        get() {
            val total = (document?.estimatedReadingMinutes ?: 0) / playbackSpeed
            return total * progress
        }

    val remainingMinutes: Float
        get() {
            val total = (document?.estimatedReadingMinutes ?: 0) / playbackSpeed
            return (total - elapsedMinutes).coerceAtLeast(0f)
        }

    val isLoaded: Boolean
        get() = document != null && paragraphCount > 0
}
