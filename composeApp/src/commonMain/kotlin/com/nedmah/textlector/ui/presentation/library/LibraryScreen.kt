package com.nedmah.textlector.ui.presentation.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.domain.model.document.DocumentSortOrder
import com.nedmah.textlector.ui.presentation.components.LectorConfirmDialog
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenu
import com.nedmah.textlector.ui.presentation.components.LectorDropdownMenuItem
import com.nedmah.textlector.ui.presentation.components.LocalWideLayout
import com.nedmah.textlector.ui.presentation.components.bar.TopBar
import com.nedmah.textlector.ui.presentation.library.components.EmptyLibrary
import com.nedmah.textlector.ui.presentation.library.components.FavoriteDocItem
import com.nedmah.textlector.ui.presentation.library.components.LibrarySkeletonScreen
import com.nedmah.textlector.ui.presentation.library.components.RenameDocumentDialog
import com.nedmah.textlector.ui.presentation.library.components.SwipeableDocItem
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.action_delete
import textlector.composeapp.generated.resources.action_see_all
import textlector.composeapp.generated.resources.delete_dialog_message
import textlector.composeapp.generated.resources.delete_dialog_title
import textlector.composeapp.generated.resources.ic_sort
import textlector.composeapp.generated.resources.library_collection_size
import textlector.composeapp.generated.resources.library_favorite_docs
import textlector.composeapp.generated.resources.library_recent_docs
import textlector.composeapp.generated.resources.library_sort
import textlector.composeapp.generated.resources.library_sort_date_added
import textlector.composeapp.generated.resources.library_sort_last_opened
import textlector.composeapp.generated.resources.library_title

private val SortButtonEdgeOffset = 12.dp

@Composable
fun LibraryScreenRoot(
    onNavigateToReader: (String) -> Unit,
    onNavigateToImport: () -> Unit,
    viewModel: LibraryViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is LibraryEffect.NavigateToReader -> onNavigateToReader(eff.documentId)
                is LibraryEffect.NavigateToImport -> onNavigateToImport()
                is LibraryEffect.ShowError -> {
                    snackbarHostState.showSnackbar(
                        message = eff.message,
                        duration = SnackbarDuration.Short
                    )
                }

            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (state.isLoading) {
            LibrarySkeletonScreen()
        } else {
            LibraryScreen(state = state, onIntent = viewModel::onEvent)
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    state.pendingDeleteDocumentId?.let {
        LectorConfirmDialog(
            title = stringResource(Res.string.delete_dialog_title),
            text = stringResource(Res.string.delete_dialog_message),
            confirmText = stringResource(Res.string.action_delete),
            onConfirm = { viewModel.onEvent(LibraryIntent.ConfirmDelete) },
            onDismiss = { viewModel.onEvent(LibraryIntent.CancelDelete) },
            destructive = true,
        )
    }

    state.documentToRename?.let { doc ->
        RenameDocumentDialog(
            document = doc,
            onConfirm = { newTitle ->
                viewModel.onEvent(LibraryIntent.RenameDocument(doc.id, newTitle))
            },
            onDismiss = { viewModel.onEvent(LibraryIntent.DismissRenameDialog) }
        )
    }
}

@Composable
private fun LibraryScreen(
    state: LibraryState,
    onIntent: (LibraryIntent) -> Unit
) {
    val isWide = LocalWideLayout.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1100.dp)
                .padding(horizontal = if (isWide) 20.dp else 0.dp),
            contentPadding = PaddingValues(bottom = 80.dp) // for MiniPlayer
        ) {

            item {
                if (isWide) Spacer(modifier = Modifier.height(32.dp)) else TopBar()
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = stringResource(Res.string.library_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = pluralStringResource(
                            Res.plurals.library_collection_size,
                            state.recentDocs.size,
                            state.recentDocs.size
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Favorites
            if (state.favoriteDocs.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(28.dp))
                    SectionHeader(
                        title = stringResource(Res.string.library_favorite_docs),
                        onAction = { /* navigation */ },
                        trailingContent = {
                            Text(
                                text = stringResource(Res.string.action_see_all),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.favoriteDocs,
                            key = { it.id }
                        ) { document ->
                            FavoriteDocItem(
                                document = document,
                                onClick = {
                                    onIntent(LibraryIntent.SelectDocument(document.id))
                                },
                                onToggleFavorite = {
                                    onIntent(LibraryIntent.ToggleFavorite(document.id, false))
                                },
                                cardWidth = if (isWide) 240.dp else 160.dp,
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
            if (state.recentDocs.isEmpty()) {
                item {
                    EmptyLibrary(
                        onImport = { onIntent(LibraryIntent.OpenImport) },
                        modifier = Modifier.padding(top = 48.dp),
                    )
                }
            } else {
                // Recent Documents
                item {
                    Spacer(modifier = Modifier.height(28.dp))

                    SectionHeader(
                        title = stringResource(Res.string.library_recent_docs),
                        onAction = null,
                        trailingContent = {
                            SortMenuButton(
                                sortOrder = state.sortOrder,
                                onSortChange = { onIntent(LibraryIntent.ChangeSortType(it)) },
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                items(
                    items = state.recentDocs,
                    key = { it.id }
                ) { document ->

                    SwipeableDocItem(
                        document = document,
                        onClick = { onIntent(LibraryIntent.SelectDocument(document.id)) },
                        onLongClick = { onIntent(LibraryIntent.OpenRenameDialog(document)) },
                        onDelete = { onIntent(LibraryIntent.RequestDelete(document.id)) },
                        onFavorite = {
                            onIntent(
                                LibraryIntent.ToggleFavorite(
                                    document.id,
                                    !document.isFavorite
                                )
                            )
                        },
                        modifier = Modifier.animateItem()
                    )
                }
            }

        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    trailingContent: @Composable ((Modifier) -> Unit)?,
    onAction: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (trailingContent != null) {
            val modifier = if (onAction != null) {
                Modifier.clickable(onClick = onAction)
            } else {
                Modifier
            }
            trailingContent(modifier)
        }
    }
}

@Composable
private fun SortMenuButton(
    sortOrder: DocumentSortOrder,
    onSortChange: (DocumentSortOrder) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.offset(x = SortButtonEdgeOffset),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_sort),
                contentDescription = stringResource(Res.string.library_sort),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LectorDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            SortOption(
                textRes = Res.string.library_sort_last_opened,
                selected = sortOrder == DocumentSortOrder.LAST_OPENED,
                onClick = { onSortChange(DocumentSortOrder.LAST_OPENED); expanded = false },
            )
            SortOption(
                textRes = Res.string.library_sort_date_added,
                selected = sortOrder == DocumentSortOrder.CREATED_AT,
                onClick = { onSortChange(DocumentSortOrder.CREATED_AT); expanded = false },
            )
        }
    }
}

@Composable
private fun SortOption(textRes: StringResource, selected: Boolean, onClick: () -> Unit) {
    LectorDropdownMenuItem(
        text = stringResource(textRes),
        selected = selected,
        onClick = onClick,
    )
}