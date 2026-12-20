package com.nedmah.textlector.ui.presentation.settings.reading

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.ui.format.formatSpeed
import com.nedmah.textlector.ui.presentation.settings.SettingsIntent
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.components.SettingsDivider
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.components.SettingsSwitchRow
import com.nedmah.textlector.ui.presentation.settings.components.SteppedSlider
import com.nedmah.textlector.ui.presentation.settings.components.SteppedSliderState
import com.nedmah.textlector.ui.presentation.settings.components.rememberSteppedSliderState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_minus
import textlector.composeapp.generated.resources.ic_plus
import textlector.composeapp.generated.resources.settings_category_reading
import textlector.composeapp.generated.resources.settings_follow_text
import textlector.composeapp.generated.resources.settings_follow_text_summary
import textlector.composeapp.generated.resources.settings_keep_screen_on
import textlector.composeapp.generated.resources.settings_keep_screen_on_summary
import textlector.composeapp.generated.resources.settings_paragraph_pause
import textlector.composeapp.generated.resources.settings_paragraph_pause_none
import textlector.composeapp.generated.resources.settings_paragraph_pause_seconds
import textlector.composeapp.generated.resources.settings_section_playback
import textlector.composeapp.generated.resources.settings_section_while_reading
import textlector.composeapp.generated.resources.settings_slider_decrease
import textlector.composeapp.generated.resources.settings_slider_increase
import textlector.composeapp.generated.resources.settings_speed
import kotlin.math.roundToInt

private const val MinSpeed = 0.5f
private const val MaxSpeed = 2f
private const val SpeedStep = 0.05f
private val StepButtonSize = 36.dp
private val StepIconSize = 18.dp

private const val MaxPauseSeconds = 2f
private const val PauseStepSeconds = 0.5f
private const val MillisPerSecond = 1000f

private val SliderSettingPadding = 16.dp
private val SliderTitleSpacing = 4.dp
private val SliderEndLabelSpacing = 12.dp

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

@Composable
private fun SpeedSetting(speed: Float, onSpeedChange: (Float) -> Unit) {
    SliderSetting(
        title = stringResource(Res.string.settings_speed),
        state = rememberSteppedSliderState(
            committedValue = speed,
            valueRange = MinSpeed..MaxSpeed,
            step = SpeedStep,
        ),
        valueLabel = { formatSpeed(it) },
        onValueCommit = onSpeedChange,
        stepButtons = true,
    )
}

@Composable
private fun ParagraphPauseSetting(pauseMs: Int, onPauseChange: (Int) -> Unit) {
    SliderSetting(
        title = stringResource(Res.string.settings_paragraph_pause),
        state = rememberSteppedSliderState(
            committedValue = pauseMs / MillisPerSecond,
            valueRange = 0f..MaxPauseSeconds,
            step = PauseStepSeconds,
        ),
        valueLabel = { pauseLabel(it) },
        onValueCommit = { onPauseChange((it * MillisPerSecond).roundToInt()) },
    )
}

@Composable
private fun SliderSetting(
    title: String,
    state: SteppedSliderState,
    valueLabel: @Composable (Float) -> String,
    onValueCommit: (Float) -> Unit,
    stepButtons: Boolean = false,
) {

    val commitStep = { steps: Int ->
        val target = state.stepped(steps)
        state.value = target
        onValueCommit(target)
    }
    val current = state.snapped()

    Column(modifier = Modifier.padding(SliderSettingPadding)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueLabel(current),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(SliderTitleSpacing))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (stepButtons) {
                StepButton(
                    icon = Res.drawable.ic_minus,
                    contentDescription = stringResource(Res.string.settings_slider_decrease, title),
                    enabled = current > state.valueRange.start,
                    onClick = { commitStep(-1) },
                )
            } else {
                SliderEndLabel(valueLabel(state.valueRange.start))
            }
            SteppedSlider(
                state = state,
                onValueCommit = onValueCommit,
                contentDescription = title,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = SliderEndLabelSpacing)
            )
            if (stepButtons) {
                StepButton(
                    icon = Res.drawable.ic_plus,
                    contentDescription = stringResource(Res.string.settings_slider_increase, title),
                    enabled = current < state.valueRange.endInclusive,
                    onClick = { commitStep(1) },
                )
            } else {
                SliderEndLabel(valueLabel(state.valueRange.endInclusive))
            }
        }
    }
}

@Composable
private fun StepButton(
    icon: DrawableResource,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(StepButtonSize),
        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(StepIconSize),
        )
    }
}

@Composable
private fun SliderEndLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun pauseLabel(seconds: Float): String =
    if (seconds <= 0f) stringResource(Res.string.settings_paragraph_pause_none)
    else stringResource(Res.string.settings_paragraph_pause_seconds, formatSeconds(seconds))

private fun formatSeconds(seconds: Float): String {
    val tenths = (seconds * 10).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
}
