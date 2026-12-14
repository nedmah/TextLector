package com.nedmah.textlector.common.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.ui.presentation.components.MiniPlayer
import com.nedmah.textlector.ui.presentation.player.PlayerIntent
import com.nedmah.textlector.ui.presentation.player.PlayerViewModel
import org.koin.compose.koinInject

@Composable
internal fun MiniPlayerHost(onOpenReader: (documentId: String) -> Unit) {
    val playerViewModel: PlayerViewModel = koinInject()
    val playerState by playerViewModel.state.collectAsStateWithLifecycle()
    if (!playerState.isLoaded) return

    MiniPlayer(
        title = playerState.document?.title.orEmpty(),
        isPlaying = playerState.isPlaying,
        isBuffering = playerState.isBuffering,
        progress = playerState.progress,
        onTap = { playerState.document?.id?.let(onOpenReader) },
        onPlayPause = {
            playerViewModel.onIntent(if (playerState.isPlaying) PlayerIntent.Pause else PlayerIntent.Play)
        },
    )
}