package com.nedmah.textlector.ui.presentation.settings.appearance

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.ui.presentation.settings.SettingsIntent
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.components.FontSizeOption
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.components.SettingsSwitchRow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.settings_category_appearance
import textlector.composeapp.generated.resources.settings_dark_mode
import textlector.composeapp.generated.resources.settings_section_font_size

@Composable
fun AppearanceSettingsScreenRoot(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val prefs = state.preferences
    SettingsScaffold(title = stringResource(Res.string.settings_category_appearance), onBack = onBack) {
        SettingsGroup {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_dark_mode),
                checked = prefs.isDarkMode ?: isSystemInDarkTheme(),
                onCheckedChange = { viewModel.onIntent(SettingsIntent.SetDarkMode(it)) }
            )
        }
        SettingsGroup(title = stringResource(Res.string.settings_section_font_size)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(12, 14, 16, 18).forEach { size ->
                    FontSizeOption(
                        size = size,
                        isSelected = prefs.fontSize == size,
                        onClick = { viewModel.onIntent(SettingsIntent.SetFontSize(size)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}