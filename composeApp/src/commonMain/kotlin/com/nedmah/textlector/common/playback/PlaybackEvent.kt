package com.nedmah.textlector.common.playback

sealed interface PlaybackEvent {
    data object DocumentNotFound : PlaybackEvent
    data object SpeakFailed : PlaybackEvent
    data object VoiceNotReady : PlaybackEvent
    data object PlaybackFinished : PlaybackEvent
}