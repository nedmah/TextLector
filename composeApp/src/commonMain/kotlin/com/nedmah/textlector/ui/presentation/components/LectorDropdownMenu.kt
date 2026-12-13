package com.nedmah.textlector.ui.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_success

private val MenuShape = RoundedCornerShape(12.dp)
private val MenuShadowElevation = 8.dp
private val MenuBorderWidth = 1.dp
private val ItemMinHeight = 48.dp
private val IconSize = 20.dp
private val CheckIconSize = 16.dp

@Composable
fun LectorDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset.Zero,
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        offset = offset,
        shape = MenuShape,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = MenuShadowElevation,
        border = BorderStroke(MenuBorderWidth, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
        content = content
    )
}

@Composable
fun LectorDropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    selected: Boolean = false,
    destructive: Boolean = false
) {
    val color =
        if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface

    DropdownMenuItem(
        text = { Text(text = text, style = MaterialTheme.typography.bodyMedium) },
        onClick = onClick,
        leadingIcon = icon?.let {
            { Icon(painter = it, contentDescription = null, modifier = Modifier.size(IconSize)) }
        },
        trailingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(Res.drawable.ic_success),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(CheckIconSize)
                )
            }
        } else null,
        colors = MenuDefaults.itemColors(textColor = color, leadingIconColor = color),
        modifier = modifier
            .heightIn(min = ItemMinHeight)
            .semantics { this.selected = selected }
    )
}