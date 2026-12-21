package com.nedmah.textlector.ui.presentation.components.loader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.nedmah.textlector.ui.theme.LectorBlue
import com.nedmah.textlector.ui.theme.LectorWave
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

private val HorizontalSize = DpSize(160.dp, 44.dp)
private val HorizontalCorner = 12.dp
private val HorizontalPadding = 14.dp
private const val HorizontalContentHeight = 0.6f // of the container height

private val RoundSize = 48.dp
private const val RoundContentWidth = 0.6f // of the diameter
private const val RoundContentHeight = 0.4f

private val PlainSize = DpSize(24.dp, 16.dp)
private const val PlainPillAlpha = 0.45f

// conveyor geometry, as fractions of the content area
private const val PillWidthFraction = 0.32f
private const val PillHeightFraction = 0.4f
private const val BarWidthFraction = 0.16f
private val MinBarWidth = 1.5.dp
private const val BarSpacing = 2.2f // in bar widths
private const val PillGap = 1.3f // in bar widths
private const val BarsPerSecond = 2.4f
private const val GrowDistance = 1.6f // in bar spacings
private const val FadeDistance = 1.4f // in bar spacings

private const val StillFrameSeconds = 1.3f // shown when system animations are off
private const val TimeWrapNanos = 3_600_000_000_000L
private const val NanosPerSecond = 1_000_000_000f

/** Indeterminate loader in the shape of the app icon's highlighted line */
@Composable
fun WaveformLoader(
    modifier: Modifier = Modifier,
    containerColor: Color = LectorBlue,
    contentColor: Color = LectorWave,
) {
    val time = rememberLoaderTime()
    Spacer(
        modifier = modifier
            .size(HorizontalSize)
            .progressSemantics()
            .background(containerColor, RoundedCornerShape(HorizontalCorner))
            .drawWithCache {
                val padding = HorizontalPadding.toPx()
                val height = size.height * HorizontalContentHeight
                val top = (size.height - height) / 2
                val geometry = conveyorGeometry(Rect(padding, top, size.width - padding, top + height))
                onDrawBehind { drawConveyor(time.value, geometry, contentColor, contentColor) }
            }
    )
}

/** Indeterminate circle loader in the shape of the app icon's highlighted line */
@Composable
fun RoundWaveformLoader(
    modifier: Modifier = Modifier,
    containerColor: Color = LectorBlue,
    contentColor: Color = LectorWave,
) {
    val time = rememberLoaderTime()
    Spacer(
        modifier = modifier
            .size(RoundSize)
            .progressSemantics()
            .background(containerColor, CircleShape)
            .drawWithCache {
                val width = size.width * RoundContentWidth
                val height = size.height * RoundContentHeight
                val area = Rect(Offset((size.width - width) / 2, (size.height - height) / 2), Size(width, height))
                val geometry = conveyorGeometry(area)
                onDrawBehind { drawConveyor(time.value, geometry, contentColor, contentColor) }
            }
    )
}

/** Loader without a container */
@Composable
fun PlainWaveformLoader(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    pillColor: Color = color.copy(alpha = PlainPillAlpha),
) {
    val time = rememberLoaderTime()
    Spacer(
        modifier = modifier
            .size(PlainSize)
            .progressSemantics()
            .drawWithCache {
                val geometry = conveyorGeometry(Rect(Offset.Zero, size))
                onDrawBehind { drawConveyor(time.value, geometry, pillColor, color) }
            }
    )
}

// Read only inside draw lambdas, so every frame is a redraw, not a recomposition
@Composable
private fun rememberLoaderTime(): State<Float> {
    val time = remember { mutableFloatStateOf(StillFrameSeconds) }
    LaunchedEffect(Unit) {
        val durationScale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
        if (durationScale == 0f) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame ->
                val elapsed = ((frame - start) % TimeWrapNanos) / NanosPerSecond
                time.floatValue = StillFrameSeconds + elapsed / durationScale
            }
        }
    }
    return time
}

private class ConveyorGeometry(
    val pillTopLeft: Offset,
    val pillSize: Size,
    val pillCorner: CornerRadius,
    val barWidth: Float,
    val barCorner: CornerRadius,
    val spacing: Float,
    val start: Float,
    val right: Float,
    val centerY: Float,
    val height: Float,
    val slots: Int,
)

private fun CacheDrawScope.conveyorGeometry(area: Rect): ConveyorGeometry {
    val pillSize = Size(area.width * PillWidthFraction, area.height * PillHeightFraction)
    val barWidth = max(MinBarWidth.toPx(), area.height * BarWidthFraction)
    val spacing = barWidth * BarSpacing
    val start = area.left + pillSize.width + barWidth * PillGap
    return ConveyorGeometry(
        pillTopLeft = Offset(area.left, area.center.y - pillSize.height / 2),
        pillSize = pillSize,
        pillCorner = CornerRadius(pillSize.height / 2),
        barWidth = barWidth,
        barCorner = CornerRadius(barWidth / 2),
        spacing = spacing,
        start = start,
        right = area.right,
        centerY = area.center.y,
        height = area.height,
        slots = ((area.right - start) / spacing).toInt() + 1,
    )
}

/** A text line on the left and wave bars that grow out of it and drift right, fading at the edge */
private fun DrawScope.drawConveyor(timeSeconds: Float, g: ConveyorGeometry, pillColor: Color, barColor: Color) {
    drawRoundRect(color = pillColor, topLeft = g.pillTopLeft, size = g.pillSize, cornerRadius = g.pillCorner)

    val travelled = timeSeconds * BarsPerSecond
    val firstBar = floor(travelled).toInt()
    val offset = (travelled - firstBar) * g.spacing

    for (slot in 0..g.slots) {
        val x = g.start + slot * g.spacing + offset
        if (x + g.barWidth > g.right) break
        val grow = ((x - g.start) / (g.spacing * GrowDistance)).coerceIn(0f, 1f)
        val fade = ((g.right - x - g.barWidth) / (g.spacing * FadeDistance)).coerceIn(0f, 1f)
        val barHeight = max(g.barWidth, g.height * barAmplitude(slot - firstBar, timeSeconds) * grow)
        drawRoundRect(
            color = barColor,
            topLeft = Offset(x, g.centerY - barHeight / 2),
            size = Size(g.barWidth, barHeight),
            cornerRadius = g.barCorner,
            alpha = fade,
        )
    }
}

// each bar keeps its own height while it travels
private fun barAmplitude(bar: Int, timeSeconds: Float): Float =
    0.3f + 0.7f * abs(sin(bar * 1.7f + timeSeconds * 1.085f) * cos(bar * 0.9f + timeSeconds * 0.455f))