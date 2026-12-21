package com.nedmah.textlector.common.playback

import kotlin.time.Clock

sealed interface SleepTimer {
    data object Off : SleepTimer
    data class At(val endsAtMs: Long) : SleepTimer
    data object EndOfParagraph : SleepTimer
}

internal fun currentTimeMs(): Long = Clock.System.now().toEpochMilliseconds()