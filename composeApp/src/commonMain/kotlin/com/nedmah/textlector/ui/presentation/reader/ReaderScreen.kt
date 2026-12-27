package com.nedmah.textlector.ui.presentation.reader

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.common.platform.util.KeepScreenOn
import com.nedmah.textlector.common.playback.PlaybackEvent
import com.nedmah.textlector.common.playback.PlaybackState
import com.nedmah.textlector.ui.format.formatMinutes
import com.nedmah.textlector.ui.presentation.player.PlayerIntent
import com.nedmah.textlector.ui.presentation.player.PlayerViewModel
import com.nedmah.textlector.ui.presentation.reader.components.PlayerControls
import com.nedmah.textlector.ui.presentation.reader.components.ReaderSettingsButton
import com.nedmah.textlector.ui.presentation.reader.components.ReaderSettingsSheet
import com.nedmah.textlector.ui.presentation.reader.components.ReaderTopBar
import com.nedmah.textlector.ui.presentation.reader.components.SleepTimerButton
import com.nedmah.textlector.ui.presentation.reader.components.SleepTimerSheet
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.playback_error_document_not_found
import textlector.composeapp.generated.resources.playback_error_speak_failed
import textlector.composeapp.generated.resources.playback_error_voice_not_ready

@Composable
fun ReaderScreenRoot(
    documentId : String,
    onNavigateBack : () -> Unit,
    readerViewModel: ReaderViewModel = koinViewModel(),
    playerViewModel: PlayerViewModel = koinInject(),
    settingsViewModel: SettingsViewModel = koinViewModel(),
){

    val readerState by readerViewModel.state.collectAsStateWithLifecycle()
    val playerState by playerViewModel.state.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    KeepScreenOn(enabled = readerState.keepScreenOn && playerState.isPlaying)

    LaunchedEffect(documentId) {
        readerViewModel.onIntent(ReaderIntent.LoadDocument(documentId))
        playerViewModel.onIntent(PlayerIntent.LoadDocument(documentId))
    }

    LaunchedEffect(Unit) {
        readerViewModel.effect.collect { effect ->
            when (effect) {
                ReaderEffect.NavigateBack -> onNavigateBack()
                is ReaderEffect.ShowError -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    LaunchedEffect(Unit) {
        playerViewModel.effect.collect { event ->
            val message = when (event) {
                PlaybackEvent.DocumentNotFound -> getString(Res.string.playback_error_document_not_found)
                PlaybackEvent.SpeakFailed -> getString(Res.string.playback_error_speak_failed)
                PlaybackEvent.VoiceNotReady -> getString(Res.string.playback_error_voice_not_ready)
                PlaybackEvent.PlaybackFinished -> null
            }
            message?.let { snackbarHostState.showSnackbar(it) }
        }
    }


    ReaderScreen(
        readerState = readerState,
        playbackState = playerState,
        snackbarHostState = snackbarHostState,
        onReaderIntent = readerViewModel::onIntent,
        onPlayerIntent = playerViewModel::onIntent,
    )

}

@Composable
fun ReaderScreen(
    readerState: ReaderState,
    playbackState: PlaybackState,
    snackbarHostState: SnackbarHostState,
    onReaderIntent: (ReaderIntent) -> Unit,
    onPlayerIntent: (PlayerIntent) -> Unit
){

    var isSleepTimerOpen by rememberSaveable { mutableStateOf(false) }
    var isReaderSettingsOpen by rememberSaveable { mutableStateOf(false) }
    var previewFontSize by rememberSaveable { mutableStateOf<Int?>(null) }

    // the current paragraph comes from the player so wait until it opens the same document
    val isPlayerReady = playbackState.document?.id == readerState.document?.id

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            ReaderTopBar(
                title = readerState.document?.title ?: "",
                isFavorite = readerState.document?.isFavorite ?: false,
                onNavigateBack = { onReaderIntent(ReaderIntent.NavigateBack) },
                onToggleFavorite = {
                    val doc = readerState.document ?: return@ReaderTopBar
                    onReaderIntent(ReaderIntent.ToggleFavorite(doc.id, !doc.isFavorite))
                }
            )
        },
        bottomBar = {
            PlayerControls(
                isPlaying = playbackState.isPlaying,
                progress = playbackState.progress,
                isEnabled = playbackState.isLoaded && !playbackState.isLoading,
                isLoading = playbackState.isLoading || playbackState.isBuffering,
                canGoNext = playbackState.currentParagraphIndex < playbackState.lastIndex,
                canGoPrevious = playbackState.currentParagraphIndex > 0,
                elapsed = formatMinutes(playbackState.elapsedMinutes),
                remaining = "-${formatMinutes(playbackState.remainingMinutes)}",
                onPlay = { onPlayerIntent(PlayerIntent.Play) },
                onPause = { onPlayerIntent(PlayerIntent.Pause) },
                onNext = { onPlayerIntent(PlayerIntent.NextParagraph) },
                onPrevious = { onPlayerIntent(PlayerIntent.PreviousParagraph) },
                onSeek = { fraction ->
                    val index = (fraction * playbackState.paragraphCount).toInt()
                        .coerceIn(0, playbackState.lastIndex)
                    onPlayerIntent(PlayerIntent.SeekToParagraph(index))
                },
                leading = {
                    ReaderSettingsButton(
                        speed = playbackState.playbackSpeed,
                        onClick = { isReaderSettingsOpen = true }
                    )
                },
                trailing = {
                    SleepTimerButton(
                        sleepTimer = playbackState.sleepTimer,
                        onClick = { isSleepTimerOpen = true }
                    )
                }
            )
        }
    ) { paddingValues ->
        if (readerState.isLoading || !isPlayerReady) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.TopCenter
            ) {
                ReaderContent(
                    paragraphCount = readerState.paragraphCount,
                    loadedParagraphs = readerState.loadedParagraphs,
                    currentParagraphIndex = playbackState.currentParagraphIndex,
                    fontSize = readerState.fontSize,
                    followText = readerState.followText,
                    onShowParagraphs = { visible, currentIndex ->
                        onReaderIntent(ReaderIntent.ShowParagraphs(visible, currentIndex))
                    },
                    onReadFromHere = { index ->
                        onPlayerIntent(PlayerIntent.SeekToParagraph(index))
                        if (!playbackState.isPlaying) onPlayerIntent(PlayerIntent.Play)
                    },
                    onTogglePlayback = {
                        onPlayerIntent(if (playbackState.isPlaying) PlayerIntent.Pause else PlayerIntent.Play)
                    },
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }
    }

    if (isReaderSettingsOpen) {
        ReaderSettingsSheet(
            state = readerState,
            onIntent = onReaderIntent,
            onFontSizePreview = { previewFontSize = it },
            onDismiss = {
                isReaderSettingsOpen = false
                previewFontSize = null
            }
        )
    }

    if (isSleepTimerOpen) {
        SleepTimerSheet(
            sleepTimer = playbackState.sleepTimer,
            onSetDuration = { onPlayerIntent(PlayerIntent.SetSleepTimer(it)) },
            onSetEndOfParagraph = { onPlayerIntent(PlayerIntent.SetSleepTimerToEndOfParagraph) },
            onExtend = { onPlayerIntent(PlayerIntent.ExtendSleepTimer) },
            onTurnOff = { onPlayerIntent(PlayerIntent.CancelSleepTimer) },
            onDismiss = { isSleepTimerOpen = false }
        )
    }
}