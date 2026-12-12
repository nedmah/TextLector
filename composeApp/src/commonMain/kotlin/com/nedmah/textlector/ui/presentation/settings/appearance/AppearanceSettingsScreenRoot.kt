package com.nedmah.textlector.ui.presentation.settings.appearance

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.domain.model.ThemeMode
import com.nedmah.textlector.ui.presentation.settings.SettingsIntent
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.components.SettingsSwitchRow
import com.nedmah.textlector.ui.presentation.settings.components.ThemeSwatch
import com.nedmah.textlector.ui.theme.LocalHighlightColor
import com.nedmah.textlector.ui.theme.ReaderParagraphStyle
import com.nedmah.textlector.ui.theme.previewColors
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.settings_category_appearance
import textlector.composeapp.generated.resources.settings_dark_mode
import textlector.composeapp.generated.resources.settings_font_preview_current
import textlector.composeapp.generated.resources.settings_font_preview_regular
import textlector.composeapp.generated.resources.settings_section_font_size
import textlector.composeapp.generated.resources.settings_section_theme
import textlector.composeapp.generated.resources.settings_theme_dark
import textlector.composeapp.generated.resources.settings_theme_light
import textlector.composeapp.generated.resources.settings_theme_system
import kotlin.math.roundToInt

private const val MinFontSize = 12
private const val MaxFontSize = 24
private const val FontSizeStep = 2
private val PreviewShape = RoundedCornerShape(12.dp)
private val HighlightBarWidth = 3.dp
private val TrackHeight = 4.dp
private val TickRadius = 1.5.dp
private val ThumbSize = 16.dp
private val ThumbRingWidth = 2.dp
private val ThumbShadow = 2.dp
private const val FontSizeStopCount = (MaxFontSize - MinFontSize) / FontSizeStep + 1

@Composable
fun AppearanceSettingsScreenRoot(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AppearanceSettingsScreen(
        themeMode = state.preferences.themeMode,
        fontSize = state.preferences.fontSize,
        onIntent = viewModel::onIntent,
        onBack = onBack,
    )
}

@Composable
private fun AppearanceSettingsScreen(
    themeMode: ThemeMode,
    fontSize: Int,
    onIntent: (SettingsIntent) -> Unit,
    onBack: () -> Unit,
) {
    SettingsScaffold(title = stringResource(Res.string.settings_category_appearance), onBack = onBack) {
        SettingsGroup(title = stringResource(Res.string.settings_section_theme)) {
            ThemeRow(
                selected = themeMode,
                onSelect = { onIntent(SettingsIntent.SetThemeMode(it)) }
            )
        }
        SettingsGroup(title = stringResource(Res.string.settings_section_font_size)) {
            FontSizeSetting(
                fontSize = fontSize,
                onFontSizeChange = { onIntent(SettingsIntent.SetFontSize(it)) }
            )
        }
    }
}

@Composable
private fun ThemeRow(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThemeMode.entries.forEach { mode ->
            ThemeSwatch(
                label = stringResource(mode.label()),
                palettes = mode.previewColors(),
                selected = mode == selected,
                onClick = { onSelect(mode) }
            )
        }
    }
}

private fun ThemeMode.label(): StringResource = when (this) {
    ThemeMode.SYSTEM -> Res.string.settings_theme_system
    ThemeMode.LIGHT -> Res.string.settings_theme_light
    ThemeMode.DARK -> Res.string.settings_theme_dark
}

@Composable
private fun FontSizeSetting(fontSize: Int, onFontSizeChange: (Int) -> Unit) {
    var sliderValue by remember(fontSize) { mutableFloatStateOf(fontSize.toFloat()) }
    val scope = rememberCoroutineScope()
    val sizeLabel = stringResource(Res.string.settings_section_font_size)

    Column(modifier = Modifier.padding(16.dp)) {
        ReaderTextPreview(fontSize = sliderValue)
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "A",
                style = ReaderParagraphStyle,
                fontSize = MinFontSize.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FontSizeSlider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = {
                    val snapped = snapToStep(sliderValue)
                    scope.launch {
                        animate(
                            initialValue = sliderValue,
                            targetValue = snapped.toFloat(),
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        ) { value, _ -> sliderValue = value }
                        onFontSizeChange(snapped)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .semantics { contentDescription = sizeLabel }
            )
            Text(
                text = "A",
                style = ReaderParagraphStyle,
                fontSize = MaxFontSize.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = snapToStep(sliderValue).toString(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun snapToStep(value: Float): Int =
    (((value - MinFontSize) / FontSizeStep).roundToInt() * FontSizeStep + MinFontSize)
        .coerceIn(MinFontSize, MaxFontSize)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FontSizeSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = MinFontSize.toFloat()..MaxFontSize.toFloat(),
        modifier = modifier,
        thumb = { FontSizeThumb() },
        track = { state -> FontSizeTrack(fraction = state.fraction()) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
private fun SliderState.fraction(): Float =
    ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)

@Composable
private fun FontSizeThumb() {
    Box(
        modifier = Modifier
            .size(ThumbSize)
            .shadow(ThumbShadow, CircleShape)
            .background(MaterialTheme.colorScheme.surface, CircleShape)
            .border(ThumbRingWidth, MaterialTheme.colorScheme.primary, CircleShape)
    )
}

@Composable
private fun FontSizeTrack(fraction: Float) {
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
        repeat(FontSizeStopCount) { index ->
            val x = size.width * index / (FontSizeStopCount - 1)
            drawCircle(
                color = if (x <= activeEnd) tickOnActive else tickOnInactive,
                radius = TickRadius.toPx(),
                center = Offset(x, centerY)
            )
        }
    }
}

@Composable
private fun ReaderTextPreview(fontSize: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PreviewShape)
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 8.dp)
    ) {
        PreviewParagraph(text = stringResource(Res.string.settings_font_preview_regular), fontSize = fontSize, isCurrent = false)
        PreviewParagraph(text = stringResource(Res.string.settings_font_preview_current), fontSize = fontSize, isCurrent = true)
    }
}

@Composable
private fun PreviewParagraph(text: String, fontSize: Float, isCurrent: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(if (isCurrent) LocalHighlightColor.current else MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(HighlightBarWidth)
                .fillMaxHeight()
                .background(
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(2.dp)
                )
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            style = ReaderParagraphStyle,
            fontSize = fontSize.sp,
            color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onBackground
        )
    }
}