package com.nedmah.textlector.ui.presentation.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.ui.presentation.reader.components.ParagraphItem
import com.nedmah.textlector.ui.presentation.reader.components.ReadFromHereButton
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_chevron_left
import textlector.composeapp.generated.resources.reader_back_to_current
import kotlin.math.abs

private const val CURRENT_PARAGRAPH_OFFSET = -200
private val BackToCurrentSize = 48.dp
private val UnloadedParagraphHeight = 120.dp

@Composable
fun ReaderContent(
    paragraphCount: Int,
    loadedParagraphs: LoadedParagraphs,
    currentParagraphIndex: Int,
    fontSize: Int,
    followText: Boolean,
    onShowParagraphs: (visible: IntRange, currentIndex: Int) -> Unit,
    onReadFromHere: (Int) -> Unit,
    onTogglePlayback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var isFollowing by remember { mutableStateOf(true) }
    var isPositioned by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val isDragged by listState.interactionSource.collectIsDraggedAsState()

    val isCurrentAbove by remember(currentParagraphIndex) {
        derivedStateOf { currentParagraphIndex < listState.firstVisibleItemIndex }
    }

    val isCurrentVisible by remember(currentParagraphIndex) {
        derivedStateOf { listState.isItemVisible(currentParagraphIndex) }
    }
    val isCurrentLoaded = loadedParagraphs[currentParagraphIndex] != null
    val shouldAutoScroll = followText && isFollowing
    val showBackToCurrent = if (followText) !isFollowing else !isCurrentVisible

    LaunchedEffect(isDragged) {
        if (isDragged) {
            isFollowing = false
            selectedIndex = null
        }
    }

    LaunchedEffect(currentParagraphIndex) {
        if (selectedIndex == currentParagraphIndex) selectedIndex = null
    }

    LaunchedEffect(currentParagraphIndex, paragraphCount) {
        snapshotFlow { listState.visibleIndexes() }
            .collect { visible -> onShowParagraphs(visible, currentParagraphIndex) }
    }

    LaunchedEffect(currentParagraphIndex, shouldAutoScroll, isCurrentLoaded) {
        if (!isCurrentLoaded) return@LaunchedEffect // scrolling to an empty place would jump once the text appears
        if (!isPositioned) {
            listState.scrollToItem(currentParagraphIndex, CURRENT_PARAGRAPH_OFFSET)
            isPositioned = true
        } else if (shouldAutoScroll) {
            listState.scrollToParagraph(currentParagraphIndex)
        }
    }

    val readFrom: (Int) -> Unit = { index ->
        selectedIndex = null
        isFollowing = true
        onReadFromHere(index)
    }

    val backToCurrent: () -> Unit = {
        if (followText) {
            isFollowing = true
        } else {
            scope.launch { listState.scrollToParagraph(currentParagraphIndex) }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 160.dp)
        ) {
            items(
                count = paragraphCount,
                key = { index -> index }
            ) { index ->
                val paragraph = loadedParagraphs[index]
                if (paragraph == null) {
                    Spacer(modifier = Modifier.fillMaxWidth().height(UnloadedParagraphHeight))
                } else {
                    ParagraphItem(
                        paragraph = paragraph,
                        isHighlighted = index == currentParagraphIndex,
                        isSelected = index == selectedIndex,
                        fontSize = fontSize,
                        onReadFromHere = { readFrom(index) },
                        onClick = {
                            selectedIndex = when (index) {
                                currentParagraphIndex -> {
                                    onTogglePlayback()
                                    null
                                }
                                selectedIndex -> null
                                else -> index
                            }
                        }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showBackToCurrent,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp),
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            BackToCurrentButton(isCurrentAbove = isCurrentAbove, onClick = backToCurrent)
        }

        AnimatedVisibility(
            visible = selectedIndex != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            ReadFromHereButton(
                onClick = { selectedIndex?.let(readFrom) }
            )
        }
    }
}

@Composable
private fun BackToCurrentButton(isCurrentAbove: Boolean, onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(BackToCurrentSize)
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_chevron_left),
            contentDescription = stringResource(Res.string.reader_back_to_current),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.rotate(if (isCurrentAbove) 90f else -90f)
        )
    }
}

private fun LazyListState.isItemVisible(index: Int): Boolean =
    layoutInfo.visibleItemsInfo.any { it.index == index }

private fun LazyListState.visibleIndexes(): IntRange {
    val items = layoutInfo.visibleItemsInfo
    return if (items.isEmpty()) firstVisibleItemIndex..firstVisibleItemIndex
    else items.first().index..items.last().index
}

// animateScrollToItem moves twice when the item isn't visible: finds it first, then aligns it
// so jump next to a distant paragraph and leave a single short animation.
private suspend fun LazyListState.scrollToParagraph(index: Int) {
    val visible = visibleIndexes()
    val isNear = index in visible.first - 1..visible.last + 1
    if (!isNear) {
        val isBelow = index > visible.last
        scrollToItem(index, if (isBelow) 2 * CURRENT_PARAGRAPH_OFFSET else 0)
    }
    animateScrollToItem(index, CURRENT_PARAGRAPH_OFFSET)
}