package com.nedmah.textlector.ui.presentation.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.nedmah.textlector.common.playback.currentTimeMs
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val TickMs = 1_000L

@Composable
fun rememberRemainingMs(endsAtMs: Long): Long {
    val remaining by produceState(initialValue = remainingUntil(endsAtMs), endsAtMs) {
        while (value > 0) {
            delay(untilNextSecond(value).milliseconds)
            value = remainingUntil(endsAtMs)
        }
    }
    return remaining
}

fun formatCountdown(remainingMs: Long): String {
    val totalSeconds = (remainingMs + TickMs - 1) / TickMs
    val minutes = totalSeconds / 60
    val seconds = (totalSeconds % 60).toString().padStart(2, '0')
    return "$minutes:$seconds"
}

private fun remainingUntil(endsAtMs: Long): Long = (endsAtMs - currentTimeMs()).coerceAtLeast(0)

private fun untilNextSecond(remainingMs: Long): Long = (remainingMs % TickMs).takeIf { it > 0 } ?: TickMs