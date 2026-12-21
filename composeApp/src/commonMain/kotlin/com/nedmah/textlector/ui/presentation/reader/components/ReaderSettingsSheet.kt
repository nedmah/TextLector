package com.nedmah.textlector.ui.presentation.reader.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.domain.model.UserPreferences
import com.nedmah.textlector.ui.presentation.reader.ReaderIntent
import com.nedmah.textlector.ui.presentation.reader.ReaderState
import com.nedmah.textlector.ui.presentation.settings.SettingsIntent
import com.nedmah.textlector.ui.presentation.settings.SettingsViewModel
import com.nedmah.textlector.ui.presentation.settings.components.FontSizeSlider
import com.nedmah.textlector.ui.presentation.settings.components.ParagraphPauseSetting
import com.nedmah.textlector.ui.presentation.settings.components.SettingsSwitchRow
import com.nedmah.textlector.ui.presentation.settings.components.SpeedSetting
import com.nedmah.textlector.ui.presentation.settings.components.rememberFontSizeSliderState
import kotlinx.coroutines.flow.distinctUntilChanged
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.reader_settings_font_size
import textlector.composeapp.generated.resources.reader_settings_title
import textlector.composeapp.generated.resources.settings_follow_text
import textlector.composeapp.generated.resources.settings_follow_text_summary
import kotlin.math.roundToInt

private val SheetHorizontalPadding = 4.dp
private val SheetBottomPadding = 16.dp
private val TitlePadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp)
private val SettingPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
private val SettingTitleSpacing = 4.dp
private const val ScrimAlpha = 0.12f


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(
    state: ReaderState,
    onIntent: (ReaderIntent) -> Unit,
    onFontSizePreview: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = ScrimAlpha),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = SheetHorizontalPadding,
                    end = SheetHorizontalPadding,
                    bottom = SheetBottomPadding
                )
        ) {
            SheetTitle()
            SpeedSetting(
                speed = state.speechSpeed,
                onSpeedChange = { onIntent(ReaderIntent.SetSpeed(it)) },
                contentPadding = SettingPadding,
            )
            FontSizeSetting(
                fontSize = state.fontSize,
                onPreview = onFontSizePreview,
                onFontSizeChange = { onIntent(ReaderIntent.SetFontSize(it)) },
            )
            ParagraphPauseSetting(
                pauseMs = state.paragraphPauseMs,
                onPauseChange = { onIntent(ReaderIntent.SetParagraphPause(it)) },
                contentPadding = SettingPadding,
                showRangeLabels = false
            )
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_follow_text),
                summary = stringResource(Res.string.settings_follow_text_summary),
                checked = state.followText,
                onCheckedChange = { onIntent(ReaderIntent.SetFollowText(it)) },
            )
        }
    }
}

@Composable
private fun SheetTitle() {
    Text(
        text = stringResource(Res.string.reader_settings_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(TitlePadding)
    )
}

@Composable
private fun FontSizeSetting(
    fontSize: Int,
    onPreview: (Int) -> Unit,
    onFontSizeChange: (Int) -> Unit
) {
    val sliderState = rememberFontSizeSliderState(fontSize)
    val currentOnPreview by rememberUpdatedState(onPreview)

    LaunchedEffect(sliderState) {
        snapshotFlow { sliderState.snapped().roundToInt() }
            .distinctUntilChanged()
            .collect { currentOnPreview(it) }
    }

    Column(modifier = Modifier.padding(SettingPadding)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.reader_settings_font_size),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = sliderState.snapped().roundToInt().toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(SettingTitleSpacing))
        FontSizeSlider(state = sliderState, onFontSizeChange = onFontSizeChange)
    }
}