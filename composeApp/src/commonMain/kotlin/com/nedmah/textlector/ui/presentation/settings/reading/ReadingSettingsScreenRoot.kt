package com.nedmah.textlector.ui.presentation.settings.reading

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.ui.presentation.settings.SettingsIntent
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.components.SteppedSlider
import com.nedmah.textlector.ui.presentation.settings.components.rememberSteppedSliderState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.settings_category_reading
import textlector.composeapp.generated.resources.settings_section_playback_speed
import kotlin.math.roundToInt

private const val MinSpeed = 0.5f
private const val MaxSpeed = 2f
private const val SpeedStep = 0.25f

@Composable
fun ReadingSettingsScreenRoot(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScaffold(title = stringResource(Res.string.settings_category_reading), onBack = onBack) {
        SettingsGroup(title = stringResource(Res.string.settings_section_playback_speed)) {
            SpeedSetting(
                speed = state.preferences.speechSpeed,
                onSpeedChange = { viewModel.onIntent(SettingsIntent.SetSpeed(it)) }
            )
        }
    }
}

@Composable
private fun SpeedSetting(speed: Float, onSpeedChange: (Float) -> Unit) {
    val sliderState = rememberSteppedSliderState(
        committedValue = speed,
        valueRange = MinSpeed..MaxSpeed,
        step = SpeedStep,
    )

    Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = formatSpeed(MinSpeed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SteppedSlider(
                state = sliderState,
                onValueCommit = onSpeedChange,
                contentDescription = stringResource(Res.string.settings_section_playback_speed),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            )
            Text(
                text = formatSpeed(MaxSpeed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = formatSpeed(sliderState.snapped()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// 1.0 -> "1×"
private fun formatSpeed(speed: Float): String {
    val hundredths = (speed * 100).roundToInt()
    val whole = hundredths / 100
    val fraction = hundredths % 100
    val text = when {
        fraction == 0 -> "$whole"
        fraction % 10 == 0 -> "$whole.${fraction / 10}"
        else -> "$whole.${fraction.toString().padStart(2, '0')}"
    }
    return "$text×"
}