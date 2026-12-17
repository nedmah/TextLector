package com.nedmah.textlector.ui.presentation.settings.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.action_back
import textlector.composeapp.generated.resources.ic_chevron_left

private val ScreenPadding = 16.dp
private val RootTitleSpacing = 24.dp
private val HeaderVerticalPadding = 8.dp
private val GroupSpacing = 20.dp
private val BottomSpacing = 32.dp
private val BackButtonEdgeOffset = (-12).dp
private val TitleAfterBackOffset = (-8).dp

@Composable
fun SettingsScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (onBack != null) {
            SubScreenHeader(
                title = title,
                onBack = onBack,
                isContentScrolled = scrollState.canScrollBackward,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = ScreenPadding)
        ) {
            if (onBack == null) RootTitle(title) else Spacer(Modifier.height(HeaderVerticalPadding))
            Column(verticalArrangement = Arrangement.spacedBy(GroupSpacing), content = content)
            Spacer(Modifier.height(BottomSpacing))
        }
    }
}

@Composable
private fun RootTitle(title: String) {
    Spacer(Modifier.height(RootTitleSpacing))
    Text(
        text = title,
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
    Spacer(Modifier.height(RootTitleSpacing))
}

@Composable
private fun SubScreenHeader(
    title: String,
    onBack: () -> Unit,
    isContentScrolled: Boolean,
) {
    val dividerAlpha by animateFloatAsState(
        targetValue = if (isContentScrolled) 1f else 0f,
        label = "settingsHeaderDivider",
    )

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = HeaderVerticalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.offset(x = BackButtonEdgeOffset)) {
                Icon(
                    painter = painterResource(Res.drawable.ic_chevron_left),
                    contentDescription = stringResource(Res.string.action_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.offset(x = TitleAfterBackOffset)
            )
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.alpha(dividerAlpha)
        )
    }
}