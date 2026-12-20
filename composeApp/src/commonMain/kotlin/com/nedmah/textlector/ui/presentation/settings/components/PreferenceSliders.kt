package com.nedmah.textlector.ui.presentation.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nedmah.textlector.ui.format.formatSpeed
import com.nedmah.textlector.ui.theme.ReaderParagraphStyle
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_minus
import textlector.composeapp.generated.resources.ic_plus
import textlector.composeapp.generated.resources.settings_paragraph_pause
import textlector.composeapp.generated.resources.settings_paragraph_pause_none
import textlector.composeapp.generated.resources.settings_paragraph_pause_seconds
import textlector.composeapp.generated.resources.settings_section_font_size
import textlector.composeapp.generated.resources.settings_slider_decrease
import textlector.composeapp.generated.resources.settings_slider_increase
import textlector.composeapp.generated.resources.settings_speed
import kotlin.math.roundToInt

private const val MinSpeed = 0.5f
private const val MaxSpeed = 2f
private const val SpeedStep = 0.05f

private const val MaxPauseSeconds = 2f
private const val PauseStepSeconds = 0.5f
private const val MillisPerSecond = 1000f

private const val MinFontSize = 12
private const val MaxFontSize = 24
private const val FontSizeStep = 2

private val DefaultSliderPadding = PaddingValues(16.dp)
private val SliderTitleSpacing = 4.dp
private val SliderEndLabelSpacing = 12.dp
private val StepButtonSize = 36.dp
private val StepIconSize = 18.dp

@Composable
fun SpeedSetting(
    speed: Float,
    onSpeedChange: (Float) -> Unit,
    contentPadding: PaddingValues = DefaultSliderPadding,
) {
    SliderSetting(
        title = stringResource(Res.string.settings_speed),
        state = rememberSteppedSliderState(
            committedValue = speed,
            valueRange = MinSpeed..MaxSpeed,
            step = SpeedStep,
        ),
        valueLabel = { formatSpeed(it) },
        onValueCommit = onSpeedChange,
        contentPadding = contentPadding,
        stepButtons = true,
    )
}

@Composable
fun ParagraphPauseSetting(
    pauseMs: Int,
    onPauseChange: (Int) -> Unit,
    contentPadding: PaddingValues = DefaultSliderPadding,
) {
    SliderSetting(
        title = stringResource(Res.string.settings_paragraph_pause),
        state = rememberSteppedSliderState(
            committedValue = pauseMs / MillisPerSecond,
            valueRange = 0f..MaxPauseSeconds,
            step = PauseStepSeconds,
        ),
        valueLabel = { pauseLabel(it) },
        onValueCommit = { onPauseChange((it * MillisPerSecond).roundToInt()) },
        contentPadding = contentPadding,
    )
}

@Composable
fun rememberFontSizeSliderState(fontSize: Int): SteppedSliderState =
    rememberSteppedSliderState(
        committedValue = fontSize.toFloat(),
        valueRange = MinFontSize.toFloat()..MaxFontSize.toFloat(),
        step = FontSizeStep.toFloat(),
    )

@Composable
fun FontSizeSlider(
    state: SteppedSliderState,
    onFontSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        FontSizeMark(size = MinFontSize)
        SteppedSlider(
            state = state,
            onValueCommit = { onFontSizeChange(it.roundToInt()) },
            contentDescription = stringResource(Res.string.settings_section_font_size),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = SliderEndLabelSpacing)
        )
        FontSizeMark(size = MaxFontSize)
    }
}

@Composable
private fun FontSizeMark(size: Int) {
    Text(
        text = "A",
        style = ReaderParagraphStyle,
        fontSize = size.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SliderSetting(
    title: String,
    state: SteppedSliderState,
    valueLabel: @Composable (Float) -> String,
    onValueCommit: (Float) -> Unit,
    contentPadding: PaddingValues,
    stepButtons: Boolean = false,
) {
    val commitStep = { steps: Int ->
        val target = state.stepped(steps)
        state.value = target
        onValueCommit(target)
    }
    val current = state.snapped()

    Column(modifier = Modifier.padding(contentPadding)) {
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