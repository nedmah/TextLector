package com.nedmah.textlector.ui.presentation.reader.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nedmah.textlector.common.platform.share.rememberTextSharer
import com.nedmah.textlector.common.platform.util.plainTextClipEntry
import com.nedmah.textlector.domain.model.Paragraph
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenu
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenuItem
import com.nedmah.textlector.ui.theme.LectorTheme
import com.nedmah.textlector.ui.theme.LocalHighlightColor
import com.nedmah.textlector.ui.theme.ReaderParagraphStyle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_copy
import textlector.composeapp.generated.resources.ic_play
import textlector.composeapp.generated.resources.ic_share
import textlector.composeapp.generated.resources.reader_copy
import textlector.composeapp.generated.resources.reader_read_from_here
import textlector.composeapp.generated.resources.reader_share

@Composable
fun ParagraphItem(
    paragraph: Paragraph,
    isHighlighted: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onReadFromHere: () -> Unit,
    fontSize: Int,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    val highlightColor = LocalHighlightColor.current
    val selectedColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val primary = MaterialTheme.colorScheme.primary
    val onBackground = MaterialTheme.colorScheme.onBackground
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer

    val animSpec = tween<Color>(durationMillis = 300)

    val backgroundColor by animateColorAsState(
        targetValue = when {
            isHighlighted -> highlightColor
            isSelected -> selectedColor
            else -> Color.Transparent
        },
        animationSpec = animSpec,
        label = "paragraph_bg"
    )

    val accentColor by animateColorAsState(
        targetValue = if (isHighlighted) primary else Color.Transparent,
        animationSpec = animSpec,
        label = "paragraph_accent"
    )

    val textColor by animateColorAsState(
        targetValue = if (isHighlighted) onPrimaryContainer else onBackground,
        animationSpec = animSpec,
        label = "paragraph_text"
    )

    var isMenuExpanded by remember { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val haptic = LocalHapticFeedback.current
    val share = rememberTextSharer()

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(backgroundColor)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        isMenuExpanded = true
                    }
                )
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(
                        color = accentColor,
                        shape = RoundedCornerShape(2.dp)
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = paragraph.text,
                style = ReaderParagraphStyle,
                fontSize = fontSize.sp,
                color = textColor,
                lineHeight = 28.sp
            )

        }

        LectorDropdownMenu(
            expanded = isMenuExpanded,
            onDismissRequest = { isMenuExpanded = false },
            offset = DpOffset(x = 20.dp, y = 0.dp)
        ) {
            LectorDropdownMenuItem(
                text = stringResource(Res.string.reader_read_from_here),
                icon = painterResource(Res.drawable.ic_play),
                onClick = {
                    isMenuExpanded = false
                    onReadFromHere()
                }
            )
            LectorDropdownMenuItem(
                text = stringResource(Res.string.reader_copy),
                icon = painterResource(Res.drawable.ic_copy),
                onClick = {
                    isMenuExpanded = false
                    scope.launch { clipboard.setClipEntry(plainTextClipEntry(paragraph.text)) }
                }
            )
            share?.let { shareText ->
                LectorDropdownMenuItem(
                    text = stringResource(Res.string.reader_share),
                    icon = painterResource(Res.drawable.ic_share),
                    onClick = {
                        isMenuExpanded = false
                        shareText(paragraph.text)
                    }
                )
            }
        }
    }
}

@Preview
@Composable
fun ParagraphItemPreview() {
    LectorTheme {
        ParagraphItem(
            paragraph = Paragraph(
                id = "1",
                documentId = "doc1",
                index = 0,
                text = "This is a sample paragraph text to demonstrate how the ParagraphItem looks in the reader view."
            ),
            isSelected = true,
            isHighlighted = false,
            onClick = {},
            onReadFromHere = {},
            fontSize = 20
        )
    }
}

@Preview
@Composable
fun ParagraphItemHighlightedPreview() {
    LectorTheme {
        ParagraphItem(
            paragraph = Paragraph(
                id = "2",
                documentId = "doc1",
                index = 1,
                text = "This is a highlighted paragraph. It usually represents the paragraph currently being read aloud."
            ),
            isSelected = false,
            isHighlighted = true,
            onClick = {},
            onReadFromHere = {},
            fontSize = 14
        )
    }
}
