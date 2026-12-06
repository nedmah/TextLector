package com.nedmah.textlector.ui.presentation.settings.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.domain.model.TtsEngineType
import com.nedmah.textlector.domain.model.VoiceGender
import com.nedmah.textlector.getPlatform
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenu
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenuItem
import com.nedmah.textlector.ui.presentation.settings.SettingsIntent
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.components.EngineRow
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.components.SettingsSection
import com.nedmah.textlector.ui.presentation.settings.components.SupertonicDownloadBanner
import com.nedmah.textlector.ui.presentation.settings.components.VoiceDownloadBanner
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_chevron_right
import textlector.composeapp.generated.resources.ic_female
import textlector.composeapp.generated.resources.ic_language
import textlector.composeapp.generated.resources.ic_male
import textlector.composeapp.generated.resources.settings_category_voice
import textlector.composeapp.generated.resources.settings_engine_piper_subtitle
import textlector.composeapp.generated.resources.settings_engine_piper_title
import textlector.composeapp.generated.resources.settings_engine_subtitle
import textlector.composeapp.generated.resources.settings_engine_supertonic_subtitle
import textlector.composeapp.generated.resources.settings_engine_supertonic_title
import textlector.composeapp.generated.resources.settings_engine_system_subtitle
import textlector.composeapp.generated.resources.settings_engine_system_title
import textlector.composeapp.generated.resources.settings_engine_title
import textlector.composeapp.generated.resources.settings_section_engine
import textlector.composeapp.generated.resources.settings_section_voice
import textlector.composeapp.generated.resources.settings_section_voice_language
import textlector.composeapp.generated.resources.settings_voice_female
import textlector.composeapp.generated.resources.settings_voice_language
import textlector.composeapp.generated.resources.settings_voice_male

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSettingsScreenRoot(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val prefs = state.preferences
    val onIntent = viewModel::onIntent
    var showEngineSheet by remember { mutableStateOf(false) }

    SettingsScaffold(title = stringResource(Res.string.settings_category_voice), onBack = onBack) {
        Column {
            // Voice gender
            SettingsSection(title = stringResource(Res.string.settings_section_voice), trailing = {
                Text(
                    text = stringResource(Res.string.settings_section_engine),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { showEngineSheet = true }
                        .padding(4.dp)
                )
            }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf(
                        VoiceGender.MALE to stringResource(Res.string.settings_voice_male),
                        VoiceGender.FEMALE to stringResource(Res.string.settings_voice_female)
                    ).forEach { (gender, label) ->
                        val isSelected = prefs.speechVoice == gender
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onIntent(SettingsIntent.SetVoice(gender)) }
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    painter = painterResource(
                                        if (gender == VoiceGender.MALE) Res.drawable.ic_male
                                        else Res.drawable.ic_female
                                    ),
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            when (state.engineType) {
                TtsEngineType.PIPER -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    VoiceDownloadBanner(
                        voiceState = state.currentVoiceState,
                        onDownload = { onIntent(SettingsIntent.DownloadSherpaVoice) },
                        onDelete = { onIntent(SettingsIntent.DeleteSherpaVoice) }
                    )
                }
                TtsEngineType.SUPERTONIC -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    SupertonicDownloadBanner(
                        downloadState = state.supertonicDownloadState,
                        onDownload = { onIntent(SettingsIntent.DownloadSupertonic) },
                        onDelete = { onIntent(SettingsIntent.DeleteSupertonic) }
                    )
                }
                TtsEngineType.SYSTEM -> {}
            }
        }

        SettingsSection(title = stringResource(Res.string.settings_section_voice_language)) {
            var expanded by remember { mutableStateOf(false) }
            val currentLabel = when (prefs.language) {
                "ru" -> "Русский"
                "en" -> "English"
                else -> prefs.language
            }

            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { expanded = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_language),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(Res.string.settings_voice_language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }


                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            painter = painterResource(Res.drawable.ic_chevron_right),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                    LectorDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        listOf("ru" to "Русский", "en" to "English").forEach { (code, label) ->
                            LectorDropdownMenuItem(
                                text = label,
                                selected = prefs.language == code,
                                onClick = {
                                    onIntent(SettingsIntent.SetLanguage(code))
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEngineSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEngineSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = stringResource(Res.string.settings_engine_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.settings_engine_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))

                if (getPlatform().hasSystemTts) { // on jvm there's none
                    // System TTS
                    EngineRow(
                        title = stringResource(Res.string.settings_engine_system_title),
                        subtitle = stringResource(Res.string.settings_engine_system_subtitle),
                        isSelected = state.engineType == TtsEngineType.SYSTEM,
                        isAvailable = true,
                        onClick = {
                            viewModel.onIntent(SettingsIntent.SetAudioEngine(TtsEngineType.SYSTEM))
                            showEngineSheet = false
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Piper
                EngineRow(
                    title = stringResource(Res.string.settings_engine_piper_title),
                    subtitle = stringResource(Res.string.settings_engine_piper_subtitle),
                    isSelected = state.engineType == TtsEngineType.PIPER,
                    isAvailable = true,
                    onClick = {
                        viewModel.onIntent(SettingsIntent.SetAudioEngine(TtsEngineType.PIPER))
                        showEngineSheet = false
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Supertonic
                EngineRow(
                    title = stringResource(Res.string.settings_engine_supertonic_title),
                    subtitle = stringResource(Res.string.settings_engine_supertonic_subtitle),
                    isSelected = state.engineType == TtsEngineType.SUPERTONIC,
                    isAvailable = true,
                    onClick = {
                        viewModel.onIntent(SettingsIntent.SetAudioEngine(TtsEngineType.SUPERTONIC))
                        showEngineSheet = false
                    }
                )
            }
        }
    }
}

@Composable
internal fun languageDisplayName(code: String): String = when (code) {
    "ru" -> "Русский"
    "en" -> "English"
    else -> code
}