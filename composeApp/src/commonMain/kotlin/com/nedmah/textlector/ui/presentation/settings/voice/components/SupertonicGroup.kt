package com.nedmah.textlector.ui.presentation.settings.voice.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.voice.SupertonicModel
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.domain.model.voice.VoiceGender
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenu
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenuItem
import com.nedmah.textlector.ui.presentation.settings.components.SettingsDivider
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.voice.RadioRowDividerInset
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceItem
import com.nedmah.textlector.ui.presentation.settings.voice.VoicePreview
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceSettingsIntent
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_chevron_right
import textlector.composeapp.generated.resources.settings_voice_group_supertonic
import textlector.composeapp.generated.resources.settings_voice_supertonic_model
import textlector.composeapp.generated.resources.settings_voice_variant

private val SupertonicCollapsedStyles = listOf(
    SupertonicModel.defaultStyle(VoiceGender.FEMALE),
    SupertonicModel.defaultStyle(VoiceGender.MALE),
)

@Composable
internal fun SupertonicGroup(
    items: List<VoiceItem>,
    selected: VoiceChoice?,
    preview: VoicePreview?,
    onIntent: (VoiceSettingsIntent) -> Unit,
) {
    // one model serves all styles, so every item shares the same download state
    val first = items.first()
    val downloadState = first.downloadState
    val isReady = downloadState is DownloadState.Ready
    val download = { onIntent(VoiceSettingsIntent.Download(first.voice)) }

    val styles = items.mapNotNull { (it.voice as? VoiceChoice.Supertonic)?.style }
    val selectedStyle = (selected as? VoiceChoice.Supertonic)?.style

    val onSelectStyle: (String) -> Unit = { style ->
        when (downloadState) {
            DownloadState.Ready -> onIntent(
                VoiceSettingsIntent.SelectVoice(
                    VoiceChoice.Supertonic(
                        style
                    )
                )
            )

            DownloadState.NotDownloaded, is DownloadState.Error -> download()
            is DownloadState.Downloading -> Unit
        }
    }

    SettingsGroup(title = stringResource(Res.string.settings_voice_group_supertonic)) {
        if (!isReady) {
            SupertonicModelRow(
                state = downloadState,
                sizeBytes = first.sizeBytes,
                onDownload = download
            )
            SettingsDivider()
        }

        listOf(VoiceGender.FEMALE, VoiceGender.MALE).forEachIndexed { index, gender ->
            if (index > 0) SettingsDivider(startInset = RadioRowDividerInset)
            val genderStyles = styles.filter { SupertonicModel.gender(it) == gender }
            val isSelected = selectedStyle != null && selectedStyle in genderStyles
            val rowStyle = if (isSelected) selectedStyle else SupertonicModel.defaultStyle(gender)
            val rowVoice = VoiceChoice.Supertonic(rowStyle)

            VoiceRadioRow(
                title = genderLabel(gender),
                summary = null,
                selected = isSelected,
                onClick = { onSelectStyle(rowStyle) },
                trailing = {
                    if (isReady) {
                        StyleDropdown(
                            styles = genderStyles,
                            current = rowStyle,
                            onSelect = onSelectStyle
                        )
                    }
                    PreviewButton(
                        voice = rowVoice,
                        durationMs = preview?.durationFor(rowVoice),
                        onIntent = onIntent
                    )
                },
            )
        }
    }
}

@Composable
private fun SupertonicModelRow(state: DownloadState, sizeBytes: Long?, onDownload: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.settings_voice_supertonic_model),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            downloadSummary(state, sizeBytes, prefix = null)?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        DownloadTrailing(state, onDownload)
    }
}

@Composable
private fun StyleDropdown(
    styles: List<String>,
    current: String,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(role = Role.Button) { expanded = true }
                .heightIn(min = 32.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.settings_voice_variant, current.drop(1).toInt()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(12.dp)
                    .rotate(90f)
            )
        }
        LectorDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            styles.forEach { style ->
                LectorDropdownMenuItem(
                    text = stringResource(Res.string.settings_voice_variant, style.drop(1).toInt()),
                    selected = style == current,
                    onClick = {
                        expanded = false
                        onSelect(style)
                    }
                )
            }
        }
    }
}