package com.nedmah.textlector.ui.presentation.player

import androidx.lifecycle.ViewModel
import com.nedmah.textlector.common.playback.PlaybackController
import com.nedmah.textlector.common.playback.PlaybackEvent
import com.nedmah.textlector.common.playback.PlaybackState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration.Companion.minutes

private val SleepTimerExtension = 5.minutes

class PlayerViewModel(
    private val controller: PlaybackController
) : ViewModel() {

    val state: StateFlow<PlaybackState> = controller.state
    val effect: Flow<PlaybackEvent> = controller.events

    fun onIntent(intent: PlayerIntent) {
        when (intent) {
            is PlayerIntent.LoadDocument -> controller.load(intent.documentId)
            PlayerIntent.Play -> controller.play()
            PlayerIntent.Pause -> controller.pause()
            PlayerIntent.NextParagraph -> controller.next()
            PlayerIntent.PreviousParagraph -> controller.previous()
            is PlayerIntent.SeekToParagraph -> controller.seekTo(intent.index)
            is PlayerIntent.ChangeSpeed -> controller.setSpeed(intent.speed)
            PlayerIntent.Stop -> controller.stop()

            is PlayerIntent.SetSleepTimer -> controller.setSleepTimer(intent.duration)
            PlayerIntent.SetSleepTimerToEndOfParagraph -> controller.setSleepTimerToEndOfParagraph()
            PlayerIntent.ExtendSleepTimer -> controller.extendSleepTimer(SleepTimerExtension)
            PlayerIntent.CancelSleepTimer -> controller.cancelSleepTimer()
        }
    }
}