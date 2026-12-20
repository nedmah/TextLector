package com.nedmah.textlector.ui.presentation.settings.reading

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.ui.format.formatSpeed
import com.nedmah.textlector.ui.presentation.settings.SettingsIntent
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.components.ParagraphPauseSetting
import com.nedmah.textlector.ui.presentation.settings.components.SettingsDivider
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.components.SettingsSwitchRow
import com.nedmah.textlector.ui.presentation.settings.components.SpeedSetting
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.settings_category_reading
import textlector.composeapp.generated.resources.settings_follow_text
import textlector.composeapp.generated.resources.settings_follow_text_summary
import textlector.composeapp.generated.resources.settings_keep_screen_on
import textlector.composeapp.generated.resources.settings_keep_screen_on_summary
import textlector.composeapp.generated.resources.settings_section_playback
import textlector.composeapp.generated.resources.settings_section_while_reading

@Composable
fun ReadingSettingsScreenRoot(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReadingSettingsScreen(
        preferences = state.preferences,
        onIntent = viewModel::onIntent,
        onBack = onBack,
    )
}

@Composable
private fun ReadingSettingsScreen(
    preferences: UserPreferences,
    onIntent: (SettingsIntent) -> Unit,
    onBack: () -> Unit,
) {
    SettingsScaffold(title = stringResource(Res.string.settings_category_reading), onBack = onBack) {
        SettingsGroup(title = stringResource(Res.string.settings_section_playback)) {
            SpeedSetting(
                speed = preferences.speechSpeed,
                onSpeedChange = { onIntent(SettingsIntent.SetSpeed(it)) }
            )
            SettingsDivider()
            ParagraphPauseSetting(
                pauseMs = preferences.paragraphPauseMs,
                onPauseChange = { onIntent(SettingsIntent.SetParagraphPause(it)) }
            )
        }
        SettingsGroup(title = stringResource(Res.string.settings_section_while_reading)) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_follow_text),
                summary = stringResource(Res.string.settings_follow_text_summary),
                checked = preferences.followText,
                onCheckedChange = { onIntent(SettingsIntent.SetFollowText(it)) }
            )
            SettingsDivider()
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_keep_screen_on),
                summary = stringResource(Res.string.settings_keep_screen_on_summary),
                checked = preferences.keepScreenOn,
                onCheckedChange = { onIntent(SettingsIntent.SetKeepScreenOn(it)) }
            )
        }
    }
}