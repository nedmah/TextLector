package com.nedmah.textlector.ui.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.domain.model.TtsEngineType
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.domain.model.VoiceGender
import com.nedmah.textlector.ui.presentation.settings.components.SettingsDivider
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsIconRowInset
import com.nedmah.textlector.ui.presentation.settings.components.SettingsRow
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_book
import textlector.composeapp.generated.resources.ic_palette
import textlector.composeapp.generated.resources.ic_storage
import textlector.composeapp.generated.resources.ic_voice
import textlector.composeapp.generated.resources.settings_category_appearance
import textlector.composeapp.generated.resources.settings_category_reading
import textlector.composeapp.generated.resources.settings_category_storage
import textlector.composeapp.generated.resources.settings_category_voice
import textlector.composeapp.generated.resources.settings_engine_piper_title
import textlector.composeapp.generated.resources.settings_engine_supertonic_title
import textlector.composeapp.generated.resources.settings_engine_system_title
import textlector.composeapp.generated.resources.settings_font_size_summary
import textlector.composeapp.generated.resources.settings_storage_summary
import textlector.composeapp.generated.resources.settings_theme_dark
import textlector.composeapp.generated.resources.settings_theme_light
import textlector.composeapp.generated.resources.settings_theme_system
import textlector.composeapp.generated.resources.settings_title
import textlector.composeapp.generated.resources.settings_voice_female
import textlector.composeapp.generated.resources.settings_voice_male

@Composable
fun SettingsScreenRoot(
    onOpenVoice: () -> Unit,
    onOpenReading: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenStorage: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(
        prefs = state.preferences,
        onOpenVoice = onOpenVoice,
        onOpenReading = onOpenReading,
        onOpenAppearance = onOpenAppearance,
        onOpenStorage = onOpenStorage,
    )
}

@Composable
private fun SettingsScreen(
    prefs: UserPreferences,
    onOpenVoice: () -> Unit,
    onOpenReading: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenStorage: () -> Unit,
) {
    SettingsScaffold(title = stringResource(Res.string.settings_title)) {
        SettingsGroup {
            SettingsRow(
                title = stringResource(Res.string.settings_category_voice),
                summary = voiceSummary(prefs),
                icon = painterResource(Res.drawable.ic_voice),
                onClick = onOpenVoice
            )
            SettingsDivider(startInset = SettingsIconRowInset)
            SettingsRow(
                title = stringResource(Res.string.settings_category_reading),
                summary = "${prefs.speechSpeed}x",
                icon = painterResource(Res.drawable.ic_book),
                onClick = onOpenReading
            )
            SettingsDivider(startInset = SettingsIconRowInset)
            SettingsRow(
                title = stringResource(Res.string.settings_category_appearance),
                summary = appearanceSummary(prefs),
                icon = painterResource(Res.drawable.ic_palette),
                onClick = onOpenAppearance
            )
        }

        SettingsGroup {
            SettingsRow(
                title = stringResource(Res.string.settings_category_storage),
                summary = stringResource(Res.string.settings_storage_summary),
                icon = painterResource(Res.drawable.ic_storage),
                onClick = onOpenStorage
            )
        }
    }
}

@Composable
private fun voiceSummary(prefs: UserPreferences): String {
    val language = languageDisplayName(prefs.language)
    val engine = stringResource(
        when (prefs.engineType) {
            TtsEngineType.SYSTEM -> Res.string.settings_engine_system_title
            TtsEngineType.PIPER -> Res.string.settings_engine_piper_title
            TtsEngineType.SUPERTONIC -> Res.string.settings_engine_supertonic_title
        }
    )
    if (prefs.engineType == TtsEngineType.SYSTEM) return "$language · $engine"
    val gender = stringResource(
        if (prefs.speechVoice == VoiceGender.MALE) Res.string.settings_voice_male
        else Res.string.settings_voice_female
    )
    return "$language · $engine, ${gender.lowercase()}"
}

@Composable
private fun appearanceSummary(prefs: UserPreferences): String {
    val theme = stringResource(
        when (prefs.isDarkMode) {
            null -> Res.string.settings_theme_system
            true -> Res.string.settings_theme_dark
            false -> Res.string.settings_theme_light
        }
    )
    return "$theme · ${stringResource(Res.string.settings_font_size_summary, prefs.fontSize)}"
}

@Composable
private fun languageDisplayName(code: String): String = when (code) {
    "ru" -> "Русский"
    "en" -> "English"
    else -> code
}