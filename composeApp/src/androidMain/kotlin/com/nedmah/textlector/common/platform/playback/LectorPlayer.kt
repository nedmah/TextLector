package com.nedmah.textlector.common.platform.playback

import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.SimpleBasePlayer
import androidx.media3.common.util.UnstableApi
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.nedmah.textlector.common.playback.PlaybackController
import com.nedmah.textlector.common.playback.PlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@UnstableApi
class LectorPlayer(
    private val controller: PlaybackController
) : SimpleBasePlayer(Looper.getMainLooper()) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    init {
        controller.state
            .onEach { invalidateState() }
            .launchIn(scope)
    }

    private companion object {
        val AVAILABLE_COMMANDS: Player.Commands = Player.Commands.Builder()
            .addAll(
                Player.COMMAND_PLAY_PAUSE,
                Player.COMMAND_STOP,
                Player.COMMAND_GET_CURRENT_MEDIA_ITEM,
                Player.COMMAND_GET_METADATA,
                Player.COMMAND_GET_TIMELINE,
                Player.COMMAND_RELEASE
            )
            .build()
    }

    override fun getState(): State {
        val playback = controller.state.value
        val document = playback.document
        val builder = State.Builder().setAvailableCommands(AVAILABLE_COMMANDS)

        if (document == null || !playback.isLoaded) {
            return builder.setPlaybackState(Player.STATE_IDLE).build()
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(document.title)
            .setArtist("${playback.currentParagraphIndex + 1} / ${playback.paragraphs.size}")
            .build()

        val item = MediaItemData.Builder(document.id)
            .setMediaItem(
                MediaItem.Builder()
                    .setMediaId(document.id)
                    .setMediaMetadata(metadata)
                    .build()
            )
            .setMediaMetadata(metadata)
            .setDurationUs(C.TIME_UNSET)
            .setIsSeekable(false)
            .build()

        return builder
            .setPlaylist(listOf(item))
            .setCurrentMediaItemIndex(0)
            .setPlayWhenReady(playback.isPlaying, Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST)
            .setPlaybackState(playback.toPlayerState())
            .build()
    }

    override fun handleSetPlayWhenReady(playWhenReady: Boolean): ListenableFuture<*> {
        if (playWhenReady) controller.play() else controller.pause()
        return Futures.immediateVoidFuture()
    }

    override fun handleStop(): ListenableFuture<*> {
        controller.stop()
        return Futures.immediateVoidFuture()
    }

    override fun handleRelease(): ListenableFuture<*> {
        scope.cancel()
        return Futures.immediateVoidFuture()
    }

    private fun PlaybackState.toPlayerState(): Int = when {
        isLoading -> Player.STATE_BUFFERING
        isPlaying && isBuffering -> Player.STATE_BUFFERING
        else -> Player.STATE_READY
    }
}