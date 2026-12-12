package com.nedmah.textlector.ui.presentation.settings.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nedmah.textlector.domain.model.ThemeMode
import com.nedmah.textlector.ui.theme.LectorTheme
import com.nedmah.textlector.ui.theme.ThemePreviewColors
import com.nedmah.textlector.ui.theme.previewColors
import org.jetbrains.compose.resources.painterResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_success

private val SwatchItemWidth = 72.dp
private val SwatchRingSize = 64.dp
private val SwatchRingWidth = 2.dp
private val SwatchRingPadding = 5.dp
private val SwatchContourWidth = 1.dp
private val SwatchLabelSpacing = 6.dp
private val SwatchClickShape = RoundedCornerShape(12.dp)
private val BadgeSize = 20.dp
private val BadgeBorderWidth = 2.dp
private val BadgeIconSize = 12.dp

// alpha stops of a corner glow: full color at the corner, fading out across the swatch
private const val GlowMidStop = 0.5f
private const val GlowMidAlpha = 0.7f
private const val AccentGlowRadius = 1.1f // of the swatch size
private const val TintGlowRadius = 0.75f

// system: light theme on the left, dark on the right
private const val SeamStart = 0.42f
private const val SeamEnd = 0.58f

@Composable
fun ThemeSwatch(
    label: String,
    palettes: List<ThemePreviewColors>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(SwatchItemWidth)
            .clip(SwatchClickShape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(SwatchRingSize)
                .border(
                    width = SwatchRingWidth,
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = CircleShape
                )
                .padding(SwatchRingPadding)
        ) {
            SwatchCircle(palettes = palettes, modifier = Modifier.fillMaxSize())
            if (selected) {
                SelectedBadge(modifier = Modifier.align(Alignment.BottomEnd))
            }
        }
        Spacer(Modifier.height(SwatchLabelSpacing))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun SwatchCircle(palettes: List<ThemePreviewColors>, modifier: Modifier) {
    val contour = MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier = modifier
            .clip(CircleShape)
            .border(SwatchContourWidth, contour, CircleShape)
    ) {
        Canvas(Modifier.fillMaxSize()) { drawThemePreview(palettes.first()) }
        if (palettes.size > 1) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            ) {
                drawThemePreview(palettes.last())
                drawRect(
                    brush = Brush.horizontalGradient(
                        SeamStart to Color.Transparent,
                        SeamEnd to Color.Black,
                    ),
                    blendMode = BlendMode.DstIn
                )
            }
        }
    }
}

private fun DrawScope.drawThemePreview(palette: ThemePreviewColors) {
    drawRect(palette.base)
    drawCornerGlow(
        color = palette.accent,
        corner = Offset(size.width, size.height),
        radius = size.minDimension * AccentGlowRadius
    )
    drawCornerGlow(
        color = palette.tint,
        corner = Offset(0f, size.height),
        radius = size.minDimension * TintGlowRadius
    )
}


private fun DrawScope.drawCornerGlow(color: Color, corner: Offset, radius: Float) {
    drawRect(
        Brush.radialGradient(
            0f to color,
            GlowMidStop to color.copy(alpha = GlowMidAlpha),
            1f to color.copy(alpha = 0f),
            center = corner,
            radius = radius
        )
    )
}

@Composable
private fun SelectedBadge(modifier: Modifier) {
    Box(
        modifier = modifier
            .size(BadgeSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .border(BadgeBorderWidth, MaterialTheme.colorScheme.surface, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_success),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(BadgeIconSize)
        )
    }
}

@Composable
private fun ThemeSwatchPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThemeSwatch("System", ThemeMode.SYSTEM.previewColors(), selected = true, onClick = {})
            ThemeSwatch("Light", ThemeMode.LIGHT.previewColors(), selected = false, onClick = {})
            ThemeSwatch("Dark", ThemeMode.DARK.previewColors(), selected = false, onClick = {})
        }
    }
}

@Preview
@Composable
private fun ThemeSwatchLightPreview() {
    LectorTheme(isDarkMode = false) { ThemeSwatchPreviewContent() }
}

@Preview
@Composable
private fun ThemeSwatchDarkPreview() {
    LectorTheme(isDarkMode = true) { ThemeSwatchPreviewContent() }
}