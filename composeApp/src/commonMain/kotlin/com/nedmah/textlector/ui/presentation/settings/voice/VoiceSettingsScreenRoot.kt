package com.nedmah.textlector.ui.presentation.settings.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.common.platform.util.languageName
import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.PiperVoices
import com.nedmah.textlector.domain.model.SupertonicModel
import com.nedmah.textlector.domain.model.VoiceChoice
import com.nedmah.textlector.domain.model.VoiceGender
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenu
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenuItem
import com.nedmah.textlector.ui.presentation.settings.components.SettingsDivider
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsRow
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.action_download
import textlector.composeapp.generated.resources.ic_chevron_right
import textlector.composeapp.generated.resources.ic_info
import textlector.composeapp.generated.resources.ic_language
import textlector.composeapp.generated.resources.settings_category_voice
import textlector.composeapp.generated.resources.settings_reading_language
import textlector.composeapp.generated.resources.settings_voice_female
import textlector.composeapp.generated.resources.settings_voice_group_piper
import textlector.composeapp.generated.resources.settings_voice_group_supertonic
import textlector.composeapp.generated.resources.settings_voice_group_system
import textlector.composeapp.generated.resources.settings_voice_male
import textlector.composeapp.generated.resources.settings_voice_needs_voice
import textlector.composeapp.generated.resources.settings_voice_none_for_language
import textlector.composeapp.generated.resources.settings_voice_size
import textlector.composeapp.generated.resources.settings_voice_supertonic_model
import textlector.composeapp.generated.resources.settings_voice_system_name
import textlector.composeapp.generated.resources.settings_voice_variant
import textlector.composeapp.generated.resources.voice_model_download_failed
import textlector.composeapp.generated.resources.voice_model_downloading

private val RadioRowDividerInset = 52.dp
private val SupertonicCollapsedStyles = listOf(
    SupertonicModel.defaultStyle(VoiceGender.FEMALE),
    SupertonicModel.defaultStyle(VoiceGender.MALE),
)

@Composable
fun VoiceSettingsScreenRoot(
    onBack: () -> Unit,
    onOpenLanguages: () -> Unit,
    viewModel: VoiceSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    VoiceSettingsScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onOpenLanguages = onOpenLanguages,
    )
}

@Composable
private fun VoiceSettingsScreen(
    state: VoiceSettingsState,
    onIntent: (VoiceSettingsIntent) -> Unit,
    onBack: () -> Unit,
    onOpenLanguages: () -> Unit,
) {
    val supertonic = state.voices.filter { it.voice is VoiceChoice.Supertonic }
    val piper = state.voices.filter { it.voice is VoiceChoice.Piper }
    val system = state.voices.firstOrNull { it.voice == VoiceChoice.System }
    val isLoaded = state.language.isNotEmpty()

    SettingsScaffold(title = stringResource(Res.string.settings_category_voice), onBack = onBack) {
        SettingsGroup {
            SettingsRow(
                title = stringResource(Res.string.settings_reading_language),
                value = if (isLoaded) languageName(state.language) else null,
                icon = painterResource(Res.drawable.ic_language),
                onClick = onOpenLanguages,
            )
        }

        if (isLoaded && (state.needsVoice || state.voices.isEmpty())) {
            VoiceWarning(
                text = stringResource(
                    if (state.voices.isEmpty()) Res.string.settings_voice_none_for_language
                    else Res.string.settings_voice_needs_voice
                )
            )
        }

        if (supertonic.isNotEmpty()) {
            SupertonicGroup(items = supertonic, selected = state.selected, onIntent = onIntent)
        }

        if (piper.isNotEmpty()) {
            SettingsGroup(title = stringResource(Res.string.settings_voice_group_piper)) {
                piper.forEachIndexed { index, item ->
                    if (index > 0) SettingsDivider(startInset = RadioRowDividerInset)
                    PiperVoiceRow(item = item, selected = state.selected == item.voice, onIntent = onIntent)
                }
            }
        }

        if (system != null) {
            SettingsGroup(title = stringResource(Res.string.settings_voice_group_system)) {
                VoiceRadioRow(
                    title = stringResource(Res.string.settings_voice_system_name),
                    summary = null,
                    selected = state.selected == VoiceChoice.System,
                    onClick = { onIntent(VoiceSettingsIntent.SelectVoice(VoiceChoice.System)) },
                )
            }
        }
    }
}

@Composable
private fun SupertonicGroup(
    items: List<VoiceItem>,
    selected: VoiceChoice?,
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
            DownloadState.Ready -> onIntent(VoiceSettingsIntent.SelectVoice(VoiceChoice.Supertonic(style)))
            DownloadState.NotDownloaded, is DownloadState.Error -> download()
            is DownloadState.Downloading -> Unit
        }
    }

    SettingsGroup(title = stringResource(Res.string.settings_voice_group_supertonic)) {
        if (!isReady) {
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
                    downloadSummary(downloadState, first.sizeBytes, prefix = null)?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                DownloadTrailing(downloadState, download)
            }
            SettingsDivider()
        }

        listOf(VoiceGender.FEMALE, VoiceGender.MALE).forEachIndexed { index, gender ->
            if (index > 0) SettingsDivider(startInset = RadioRowDividerInset)
            val genderStyles = styles.filter { SupertonicModel.gender(it) == gender }
            val isSelected = selectedStyle != null && selectedStyle in genderStyles
            val rowStyle = if (isSelected) selectedStyle else SupertonicModel.defaultStyle(gender)

            VoiceRadioRow(
                title = genderLabel(gender),
                summary = null,
                selected = isSelected,
                onClick = { onSelectStyle(rowStyle) },
                trailing = {
                    if (isReady) {
                        StyleDropdown(styles = genderStyles, current = rowStyle, onSelect = onSelectStyle)
                    }
                },
            )
        }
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

@Composable
private fun PiperVoiceRow(
    item: VoiceItem,
    selected: Boolean,
    onIntent: (VoiceSettingsIntent) -> Unit,
) {
    val voice = item.voice as VoiceChoice.Piper
    val model = PiperVoices.findById(voice.modelId)
    val state = item.downloadState
    val download = { onIntent(VoiceSettingsIntent.Download(voice)) }

    VoiceRadioRow(
        title = model?.name ?: voice.modelId,
        summary = downloadSummary(state, item.sizeBytes, prefix = model?.gender?.let { genderLabel(it) }),
        selected = selected,
        onClick = {
            when (state) {
                DownloadState.Ready -> onIntent(VoiceSettingsIntent.SelectVoice(voice))
                DownloadState.NotDownloaded, is DownloadState.Error -> download()
                is DownloadState.Downloading -> Unit
            }
        },
        trailing = { DownloadTrailing(state, download) },
    )
}

@Composable
private fun VoiceRadioRow(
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
private fun DownloadTrailing(state: DownloadState, onDownload: () -> Unit) {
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
private fun VoiceWarning(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_info),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

@Composable
private fun downloadSummary(state: DownloadState, sizeBytes: Long?, prefix: String?): String? {
    val status = when (state) {
        DownloadState.Ready -> null
        DownloadState.NotDownloaded ->
            sizeBytes?.let { stringResource(Res.string.settings_voice_size, (it / 1_000_000).toInt()) }
        is DownloadState.Downloading ->
            stringResource(Res.string.voice_model_downloading, (state.progress * 100).toInt())
        is DownloadState.Error -> stringResource(Res.string.voice_model_download_failed)
    }
    return listOfNotNull(prefix, status).joinToString(" · ").ifEmpty { null }
}

@Composable
private fun genderLabel(gender: VoiceGender): String = stringResource(
    if (gender == VoiceGender.MALE) Res.string.settings_voice_male else Res.string.settings_voice_female
)