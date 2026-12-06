package com.nedmah.textlector.common.platform.playback

import com.nedmah.textlector.common.playback.PlaybackController
import com.nedmah.textlector.common.playback.PlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoCenter
import platform.MediaPlayer.MPNowPlayingInfoPropertyPlaybackRate
import platform.MediaPlayer.MPRemoteCommand
import platform.MediaPlayer.MPRemoteCommandCenter
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess

/** Lock screen / Control Center info and remote commands */
class IosNowPlaying(private val controller: PlaybackController) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    init {
        registerRemoteCommands()
        controller.state
            .onEach(::updateNowPlaying)
            .launchIn(scope)
    }

    private fun registerRemoteCommands() {
        val center = MPRemoteCommandCenter.sharedCommandCenter()
        center.playCommand.handle { controller.play() }
        center.pauseCommand.handle { controller.pause() }
        center.togglePlayPauseCommand.handle { controller.togglePlayPause() }
        center.nextTrackCommand.handle { controller.next() }
        center.previousTrackCommand.handle { controller.previous() }
    }

    private fun MPRemoteCommand.handle(action: () -> Unit) {
        enabled = true
        addTargetWithHandler { _ ->
            scope.launch { action() }
            MPRemoteCommandHandlerStatusSuccess
        }
    }

    private fun updateNowPlaying(state: PlaybackState) {
        val center = MPNowPlayingInfoCenter.defaultCenter()
        val document = state.document
        if (document == null || !state.isLoaded) {
            center.nowPlayingInfo = null
            return
        }
        center.nowPlayingInfo = mapOf<Any?, Any?>(
            MPMediaItemPropertyTitle to document.title,
            MPMediaItemPropertyArtist to "${state.currentParagraphIndex + 1} / ${state.paragraphs.size}",
            MPNowPlayingInfoPropertyPlaybackRate to if (state.isPlaying) 1.0 else 0.0
        )
    }
}