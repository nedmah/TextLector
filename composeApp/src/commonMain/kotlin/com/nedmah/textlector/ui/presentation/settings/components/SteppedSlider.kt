package com.nedmah.textlector.ui.presentation.settings.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val TrackHeight = 4.dp
private val TickRadius = 1.5.dp
private val ThumbSize = 16.dp
private val ThumbRingWidth = 2.dp
private val ThumbShadow = 2.dp


@Stable
class SteppedSliderState(
    initialValue: Float,
    val valueRange: ClosedFloatingPointRange<Float>,
    val step: Float,
) {
    var value by mutableFloatStateOf(initialValue)

    val stopCount: Int = ((valueRange.endInclusive - valueRange.start) / step).roundToInt() + 1

    val fraction: Float
        get() = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(
            0f,
            1f
        )

    fun snapped(): Float {
        val stepIndex = ((value - valueRange.start) / step).roundToInt()
        return (valueRange.start + stepIndex * step).coerceIn(
            valueRange.start,
            valueRange.endInclusive
        )
    }
}

@Composable
fun rememberSteppedSliderState(
    committedValue: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
): SteppedSliderState = remember(committedValue, valueRange, step) {
    SteppedSliderState(committedValue, valueRange, step)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SteppedSlider(
    state: SteppedSliderState,
    onValueCommit: (Float) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    Slider(
        value = state.value,
        onValueChange = { state.value = it },
        onValueChangeFinished = {
            val target = state.snapped()
            scope.launch {
                animate(
                    initialValue = state.value,
                    targetValue = target,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                ) { value, _ -> state.value = value }
                onValueCommit(target)
            }
        },
        valueRange = state.valueRange,
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        thumb = { SteppedSliderThumb() },
        track = { SteppedSliderTrack(fraction = state.fraction, stopCount = state.stopCount) },
    )
}

@Composable
private fun SteppedSliderThumb() {
    Box(
        modifier = Modifier
            .size(ThumbSize)
            .shadow(ThumbShadow, CircleShape)
            .background(MaterialTheme.colorScheme.surface, CircleShape)
            .border(ThumbRingWidth, MaterialTheme.colorScheme.primary, CircleShape)
    )
}

@Composable
private fun SteppedSliderTrack(fraction: Float, stopCount: Int) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val tickOnActive = MaterialTheme.colorScheme.onPrimary
    val tickOnInactive = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(TrackHeight)
    ) {
        val centerY = size.height / 2
        val activeEnd = size.width * fraction
        drawLine(
            color = inactiveColor,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = size.height,
            cap = StrokeCap.Round
        )
        drawLine(
            color = activeColor,
            start = Offset(0f, centerY),
            end = Offset(activeEnd, centerY),
            strokeWidth = size.height,
            cap = StrokeCap.Round
        )
        repeat(stopCount) { index ->
            val x = size.width * index / (stopCount - 1)
            drawCircle(
                color = if (x <= activeEnd) tickOnActive else tickOnInactive,
                radius = TickRadius.toPx(),
                center = Offset(x, centerY)
            )
        }
    }
}