package com.nedmah.textlector.ui.presentation.settings.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.domain.model.ThemeMode
import com.nedmah.textlector.ui.presentation.settings.SettingsIntent
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.components.SteppedSlider
import com.nedmah.textlector.ui.presentation.settings.components.ThemeSwatch
import com.nedmah.textlector.ui.presentation.settings.components.rememberSteppedSliderState
import com.nedmah.textlector.ui.theme.LocalHighlightColor
import com.nedmah.textlector.ui.theme.ReaderParagraphStyle
import com.nedmah.textlector.ui.theme.previewColors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.settings_category_appearance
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

    val sliderState = rememberSteppedSliderState(
        committedValue = fontSize.toFloat(),
        valueRange = MinFontSize.toFloat()..MaxFontSize.toFloat(),
        step = FontSizeStep.toFloat(),
    )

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
            SteppedSlider(
                state = sliderState,
                onValueCommit = { onFontSizeChange(it.roundToInt()) },
                contentDescription = stringResource(Res.string.settings_section_font_size),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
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
private fun SliderState.fraction(): Float =
    ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)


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