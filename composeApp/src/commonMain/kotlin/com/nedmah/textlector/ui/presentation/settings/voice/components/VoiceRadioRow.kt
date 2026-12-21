package com.nedmah.textlector.ui.presentation.settings.voice.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.voice.VoiceGender
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.action_download
import textlector.composeapp.generated.resources.settings_voice_female
import textlector.composeapp.generated.resources.settings_voice_male
import textlector.composeapp.generated.resources.settings_voice_size
import textlector.composeapp.generated.resources.voice_model_download_failed
import textlector.composeapp.generated.resources.voice_model_downloading

@Composable
internal fun VoiceRadioRow(
    title: String,
    summary: String?,
    selected: Boolean,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (summary != null) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing()
    }
}

@Composable
internal fun DownloadTrailing(state: DownloadState, onDownload: () -> Unit) {
    when (state) {
        DownloadState.Ready -> Unit
        is DownloadState.Downloading -> {
            if (state.progress <= 0f) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                CircularProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            }
        }

        DownloadState.NotDownloaded, is DownloadState.Error -> {
            TextButton(onClick = onDownload) {
                Text(stringResource(Res.string.action_download))
            }
        }
    }
}

@Composable
internal fun downloadSummary(state: DownloadState, sizeBytes: Long?, prefix: String?): String? {
    val status = when (state) {
        DownloadState.Ready -> null
        DownloadState.NotDownloaded ->
            sizeBytes?.let {
                stringResource(
                    Res.string.settings_voice_size,
                    (it / 1_000_000).toInt()
                )
            }

        is DownloadState.Downloading ->
            stringResource(Res.string.voice_model_downloading, (state.progress * 100).toInt())

        is DownloadState.Error -> stringResource(Res.string.voice_model_download_failed)
    }
    return listOfNotNull(prefix, status).joinToString(" · ").ifEmpty { null }
}

@Composable
internal fun genderLabel(gender: VoiceGender): String = stringResource(
    if (gender == VoiceGender.MALE) Res.string.settings_voice_male else Res.string.settings_voice_female
)

