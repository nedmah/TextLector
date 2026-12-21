package com.nedmah.textlector.ui.presentation.settings.voice.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceSettingsIntent
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_play
import textlector.composeapp.generated.resources.ic_stop
import textlector.composeapp.generated.resources.settings_voice_preview_play
import textlector.composeapp.generated.resources.settings_voice_preview_stop

private val PreviewButtonSize = 40.dp
private val PreviewRingWidth = 2.dp
private const val PreviewFadeMs = 200

@Composable
internal fun PreviewButton(
    voice: VoiceChoice,
    durationMs: Long?,
    onIntent: (VoiceSettingsIntent) -> Unit,
) {
    val playing = durationMs != null
    val primary = MaterialTheme.colorScheme.primary
    val containerColor by animateColorAsState(
        targetValue = if (playing) primary.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = tween(PreviewFadeMs),
    )
    val progress = remember { Animatable(0f) }
    LaunchedEffect(durationMs) {
        progress.snapTo(0f)
        if (durationMs != null) {
            progress.animateTo(1f, tween(durationMs.toInt(), easing = LinearEasing))
        }
    }

    IconButton(
        onClick = {
            onIntent(
                if (playing) VoiceSettingsIntent.StopPreview else VoiceSettingsIntent.PlayPreview(
                    voice
                )
            )
        },
        modifier = Modifier
            .size(PreviewButtonSize)
            .drawProgressRing(progress = { progress.value }, color = primary),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = primary
        ),
    ) {
        AnimatedContent(
            targetState = playing,
            transitionSpec = {
                (fadeIn(tween(PreviewFadeMs)) + scaleIn(
                    tween(PreviewFadeMs),
                    initialScale = 0.6f
                )) togetherWith
                        (fadeOut(tween(PreviewFadeMs)) + scaleOut(
                            tween(PreviewFadeMs),
                            targetScale = 0.6f
                        ))
            },
        ) { isPlaying ->
            if (isPlaying) {
                Icon(
                    painter = painterResource(Res.drawable.ic_stop),
                    contentDescription = stringResource(Res.string.settings_voice_preview_stop),
                    modifier = Modifier.size(12.dp),
                )
            } else {
                Icon(
                    painter = painterResource(Res.drawable.ic_play),
                    contentDescription = stringResource(Res.string.settings_voice_preview_play),
                    modifier = Modifier.size(width = 11.dp, height = 14.dp),
                )
            }
        }
    }
}

private fun Modifier.drawProgressRing(progress: () -> Float, color: Color) = drawWithContent {
    drawContent()
    val value = progress()
    if (value <= 0f) return@drawWithContent
    val stroke = PreviewRingWidth.toPx()
    val inset = stroke / 2
    drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = 360f * value,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = Size(size.width - stroke, size.height - stroke),
        style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
}
