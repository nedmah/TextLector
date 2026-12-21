package com.nedmah.textlector.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.nedmah.textlector.domain.model.preferences.ThemeMode

@Immutable
data class ThemePreviewColors(
    val base: Color,
    val accent: Color,
    val tint: Color,
)

val LightThemePreview = ThemePreviewColors(
    base = BackgroundLight,
    accent = LectorBlue,
    tint = TertiaryGlowLight,
)

val DarkThemePreview = ThemePreviewColors(
    base = BackgroundDark,
    accent = LectorBlueLight,
    tint = TertiaryGlowDark,
)

// one palette = a gradient swatch, two palettes = a swatch split diagonally
fun ThemeMode.previewColors(): List<ThemePreviewColors> = when (this) {
    ThemeMode.SYSTEM -> listOf(LightThemePreview, DarkThemePreview)
    ThemeMode.LIGHT -> listOf(LightThemePreview)
    ThemeMode.DARK -> listOf(DarkThemePreview)
}