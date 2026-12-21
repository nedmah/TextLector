package com.nedmah.textlector.ui.presentation.settings.voice.components

import androidx.compose.runtime.Composable
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.voice.PiperVoices
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceItem
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceSettingsIntent

@Composable
internal fun PiperVoiceRow(
    item: VoiceItem,
    selected: Boolean,
    previewDurationMs: Long?,
    onIntent: (VoiceSettingsIntent) -> Unit,
) {
    val voice = item.voice as VoiceChoice.Piper
    val model = PiperVoices.findById(voice.modelId)
    val state = item.downloadState
    val download = { onIntent(VoiceSettingsIntent.Download(voice)) }

    VoiceRadioRow(
        title = model?.name ?: voice.modelId,
        summary = downloadSummary(
            state,
            item.sizeBytes,
            prefix = model?.gender?.let { genderLabel(it) }),
        selected = selected,
        onClick = {
            when (state) {
                DownloadState.Ready -> onIntent(VoiceSettingsIntent.SelectVoice(voice))
                DownloadState.NotDownloaded, is DownloadState.Error -> download()
                is DownloadState.Downloading -> Unit
            }
        },
        trailing = {
            PreviewButton(voice = voice, durationMs = previewDurationMs, onIntent = onIntent)
            DownloadTrailing(state, download)
        },
    )
}