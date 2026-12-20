package com.nedmah.textlector.ui.presentation.reader.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nedmah.textlector.common.playback.SleepTimer
import com.nedmah.textlector.ui.presentation.player.formatCountdown
import com.nedmah.textlector.ui.presentation.player.rememberRemainingMs
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_bedtime
import textlector.composeapp.generated.resources.ic_bedtime_filled
import textlector.composeapp.generated.resources.sleep_timer_end_of_paragraph
import textlector.composeapp.generated.resources.sleep_timer_extend
import textlector.composeapp.generated.resources.sleep_timer_hint
import textlector.composeapp.generated.resources.sleep_timer_minutes
import textlector.composeapp.generated.resources.sleep_timer_stops_after_paragraph
import textlector.composeapp.generated.resources.sleep_timer_stops_at
import textlector.composeapp.generated.resources.sleep_timer_title
import textlector.composeapp.generated.resources.sleep_timer_turn_off
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

private val SheetHorizontalPadding = 20.dp
private val SheetBottomPadding = 24.dp
private val SectionSpacing = 16.dp
private val ItemSpacing = 8.dp
private val OptionHeight = 48.dp
private val OptionShape = RoundedCornerShape(12.dp)
private val OptionBorderWidth = 1.dp
private val HeaderIconSize = 20.dp

private val TimerDurations = listOf(15.minutes, 30.minutes, 45.minutes, 60.minutes)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerSheet(
    sleepTimer: SleepTimer,
    onSetDuration: (Duration) -> Unit,
    onSetEndOfParagraph: () -> Unit,
    onExtend: () -> Unit,
    onTurnOff: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val runAndClose: (() -> Unit) -> Unit = { action ->
        action()
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = SheetHorizontalPadding,
                    end = SheetHorizontalPadding,
                    bottom = SheetBottomPadding
                ),
            verticalArrangement = Arrangement.spacedBy(SectionSpacing)
        ) {
            SleepTimerHeader()

            when (sleepTimer) {
                SleepTimer.Off -> SleepTimerHint()
                is SleepTimer.At -> CountdownStatus(
                    endsAtMs = sleepTimer.endsAtMs,
                    onExtend = onExtend,
                    onTurnOff = { runAndClose(onTurnOff) }
                )
                SleepTimer.EndOfParagraph -> EndOfParagraphStatus(
                    onTurnOff = { runAndClose(onTurnOff) }
                )
            }

            SleepTimerOptions(
                isEndOfParagraph = sleepTimer == SleepTimer.EndOfParagraph,
                onSetDuration = { duration -> runAndClose { onSetDuration(duration) } },
                onSetEndOfParagraph = { runAndClose(onSetEndOfParagraph) }
            )
        }
    }
}

@Composable
private fun SleepTimerHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ItemSpacing)
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_bedtime_filled),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(HeaderIconSize)
        )
        Text(
            text = stringResource(Res.string.sleep_timer_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SleepTimerHint() {
    Text(
        text = stringResource(Res.string.sleep_timer_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun CountdownStatus(
    endsAtMs: Long,
    onExtend: () -> Unit,
    onTurnOff: () -> Unit,
) {
    val remainingMs = rememberRemainingMs(endsAtMs)

    Column(verticalArrangement = Arrangement.spacedBy(SectionSpacing)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = formatCountdown(remainingMs),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(Res.string.sleep_timer_stops_at, formatClockTime(endsAtMs)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TimerActions(onExtend = onExtend, onTurnOff = onTurnOff)
    }
}

@Composable
private fun EndOfParagraphStatus(onTurnOff: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(SectionSpacing)) {
        Text(
            text = stringResource(Res.string.sleep_timer_stops_after_paragraph),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        TimerActions(onExtend = null, onTurnOff = onTurnOff)
    }
}

@Composable
private fun TimerActions(
    onExtend: (() -> Unit)?,
    onTurnOff: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        if (onExtend != null) {
            OutlinedButton(
                onClick = onExtend,
                shape = OptionShape,
                modifier = Modifier.weight(1f).height(OptionHeight)
            ) {
                Text(stringResource(Res.string.sleep_timer_extend))
            }
        }
        OutlinedButton(
            onClick = onTurnOff,
            shape = OptionShape,
            border = BorderStroke(OptionBorderWidth, MaterialTheme.colorScheme.error),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.weight(1f).height(OptionHeight)
        ) {
            Text(stringResource(Res.string.sleep_timer_turn_off))
        }
    }
}

@Composable
private fun SleepTimerOptions(
    isEndOfParagraph: Boolean,
    onSetDuration: (Duration) -> Unit,
    onSetEndOfParagraph: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        Row(horizontalArrangement = Arrangement.spacedBy(ItemSpacing)) {
            TimerDurations.forEach { duration ->
                TimerOption(
                    label = stringResource(
                        Res.string.sleep_timer_minutes,
                        duration.inWholeMinutes.toInt()
                    ),
                    onClick = { onSetDuration(duration) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        TimerOption(
            label = stringResource(Res.string.sleep_timer_end_of_paragraph),
            isSelected = isEndOfParagraph,
            onClick = onSetEndOfParagraph,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TimerOption(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.height(OptionHeight),
        shape = OptionShape,
        color = if (isSelected) colors.primary else colors.surface,
        contentColor = if (isSelected) colors.onPrimary else colors.onSurface,
        border = if (isSelected) null else BorderStroke(OptionBorderWidth, colors.outline),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}

private fun formatClockTime(epochMs: Long): String {
    val time = Instant.fromEpochMilliseconds(epochMs)
        .toLocalDateTime(TimeZone.currentSystemDefault())
    return "${time.hour.twoDigits()}:${time.minute.twoDigits()}"
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')