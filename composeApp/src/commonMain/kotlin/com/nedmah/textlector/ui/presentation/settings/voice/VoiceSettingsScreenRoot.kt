package com.nedmah.textlector.ui.presentation.settings.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.common.platform.util.languageName
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.ui.presentation.settings.components.SettingsDivider
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsRow
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.voice.components.PiperVoiceRow
import com.nedmah.textlector.ui.presentation.settings.voice.components.SupertonicGroup
import com.nedmah.textlector.ui.presentation.settings.voice.components.VoiceRadioRow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_info
import textlector.composeapp.generated.resources.ic_language
import textlector.composeapp.generated.resources.settings_category_voice
import textlector.composeapp.generated.resources.settings_reading_language
import textlector.composeapp.generated.resources.settings_voice_group_piper
import textlector.composeapp.generated.resources.settings_voice_group_system
import textlector.composeapp.generated.resources.settings_voice_needs_voice
import textlector.composeapp.generated.resources.settings_voice_none_for_language
import textlector.composeapp.generated.resources.settings_voice_system_name


internal val RadioRowDividerInset = 52.dp
@Composable
fun VoiceSettingsScreenRoot(
    onBack: () -> Unit,
    onOpenLanguages: () -> Unit,
    viewModel: VoiceSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onIntent(VoiceSettingsIntent.StopPreview) }
    DisposableEffect(Unit) {
        onDispose { viewModel.onIntent(VoiceSettingsIntent.StopPreview) }
    }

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
            SupertonicGroup(
                items = supertonic,
                selected = state.selected,
                preview = state.preview,
                onIntent = onIntent
            )
        }

        if (piper.isNotEmpty()) {
            SettingsGroup(title = stringResource(Res.string.settings_voice_group_piper)) {
                piper.forEachIndexed { index, item ->
                    if (index > 0) SettingsDivider(startInset = RadioRowDividerInset)
                    PiperVoiceRow(
                        item = item,
                        selected = state.selected == item.voice,
                        previewDurationMs = state.preview?.durationFor(item.voice),
                        onIntent = onIntent
                    )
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
