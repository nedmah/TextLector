package com.nedmah.textlector.ui.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.common.platform.util.languageName
import com.nedmah.textlector.domain.model.PiperVoices
import com.nedmah.textlector.domain.model.SupertonicModel
import com.nedmah.textlector.domain.model.ThemeMode
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.domain.model.VoiceChoice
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
import textlector.composeapp.generated.resources.settings_font_size_summary
import textlector.composeapp.generated.resources.settings_storage_summary
import textlector.composeapp.generated.resources.settings_theme_dark
import textlector.composeapp.generated.resources.settings_theme_light
import textlector.composeapp.generated.resources.settings_theme_system
import textlector.composeapp.generated.resources.settings_title
import textlector.composeapp.generated.resources.settings_voice_female
import textlector.composeapp.generated.resources.settings_voice_male
import textlector.composeapp.generated.resources.settings_voice_system_name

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
private fun voiceSummary(prefs: UserPreferences): String =
    "${languageName(prefs.language)} · ${voiceName(prefs.voice)}"

@Composable
private fun voiceName(voice: VoiceChoice): String = when (voice) {
    VoiceChoice.System -> stringResource(Res.string.settings_voice_system_name)
    is VoiceChoice.Piper -> {
        val name = PiperVoices.findById(voice.modelId)?.name ?: voice.modelId
        "${stringResource(Res.string.settings_engine_piper_title)}, $name"
    }
    is VoiceChoice.Supertonic -> {
        val gender = stringResource(
            if (SupertonicModel.gender(voice.style) == VoiceGender.MALE) Res.string.settings_voice_male
            else Res.string.settings_voice_female
        )
        "${stringResource(Res.string.settings_engine_supertonic_title)}, ${gender.lowercase()} ${voice.style.drop(1)}"
    }
}

@Composable
private fun appearanceSummary(prefs: UserPreferences): String {
    val theme = stringResource(
        when (prefs.themeMode) {
            ThemeMode.SYSTEM -> Res.string.settings_theme_system
            ThemeMode.LIGHT -> Res.string.settings_theme_light
            ThemeMode.DARK -> Res.string.settings_theme_dark
        }
    )
    return "$theme · ${stringResource(Res.string.settings_font_size_summary, prefs.fontSize)}"
}