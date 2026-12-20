package com.nedmah.textlector.ui.presentation.reader.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nedmah.textlector.common.playback.SleepTimer
import com.nedmah.textlector.ui.presentation.player.formatCountdown
import com.nedmah.textlector.ui.presentation.player.rememberRemainingMs
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_bedtime
import textlector.composeapp.generated.resources.ic_bedtime_filled
import textlector.composeapp.generated.resources.sleep_timer_title

private val ButtonWidth = 48.dp
private val ButtonShape = RoundedCornerShape(8.dp)
private val ButtonVerticalPadding = 4.dp
private val IconSize = 22.dp

private const val EndOfParagraphMark = "¶"

@Composable
fun SleepTimerButton(
    sleepTimer: SleepTimer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isActive = sleepTimer != SleepTimer.Off

    val tint = if (isActive) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = modifier
            .width(ButtonWidth)
            .clip(ButtonShape)
            .clickable(onClick = onClick)
            .padding(vertical = ButtonVerticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(
                if (isActive) Res.drawable.ic_bedtime_filled else Res.drawable.ic_bedtime
            ),
            contentDescription = stringResource(Res.string.sleep_timer_title),
            tint = tint,
            modifier = Modifier.size(IconSize)
        )
        SleepTimerCaption(sleepTimer = sleepTimer, color = tint)
    }
}

@Composable
private fun SleepTimerCaption(sleepTimer: SleepTimer, color: Color) {
    val text = when (sleepTimer) {
        SleepTimer.Off -> return
        is SleepTimer.At -> formatCountdown(rememberRemainingMs(sleepTimer.endsAtMs))
        SleepTimer.EndOfParagraph -> EndOfParagraphMark
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        maxLines = 1
    )
}