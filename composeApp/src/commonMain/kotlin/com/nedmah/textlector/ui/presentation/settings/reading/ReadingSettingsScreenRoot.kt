package com.nedmah.textlector.ui.presentation.settings.reading

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.ui.presentation.settings.SettingsIntent
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.components.SpeedSlider
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.settings_category_reading
import textlector.composeapp.generated.resources.settings_section_playback_speed

@Composable
fun ReadingSettingsScreenRoot(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScaffold(title = stringResource(Res.string.settings_category_reading), onBack = onBack) {
        SettingsGroup(title = stringResource(Res.string.settings_section_playback_speed)) {
            SpeedSlider(
                speed = state.preferences.speechSpeed,
                onSpeedChange = { viewModel.onIntent(SettingsIntent.SetSpeed(it)) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}