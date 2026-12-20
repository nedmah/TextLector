package com.nedmah.textlector.ui.presentation.player

import kotlin.time.Duration

sealed interface PlayerIntent {
    data class LoadDocument(val documentId: String) :
        PlayerIntent

    data object Play : PlayerIntent
    data object Pause : PlayerIntent
    data object NextParagraph : PlayerIntent
    data object PreviousParagraph : PlayerIntent
    data class SeekToParagraph(val index: Int) : PlayerIntent

    data class ChangeSpeed(val speed: Float) : PlayerIntent
    data object Stop : PlayerIntent

    data class SetSleepTimer(val duration: Duration) : PlayerIntent
    data object SetSleepTimerToEndOfParagraph : PlayerIntent
    data object ExtendSleepTimer : PlayerIntent
    data object CancelSleepTimer : PlayerIntent
}