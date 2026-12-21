package com.nedmah.textlector.ui.presentation.settings.storage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.common.platform.util.languageName
import com.nedmah.textlector.domain.model.voice.PiperVoices
import com.nedmah.textlector.ui.presentation.components.LectorConfirmDialog
import com.nedmah.textlector.ui.presentation.settings.components.SettingsDivider
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.action_delete
import textlector.composeapp.generated.resources.ic_delete
import textlector.composeapp.generated.resources.settings_category_storage
import textlector.composeapp.generated.resources.settings_engine_piper_title
import textlector.composeapp.generated.resources.settings_engine_supertonic_title
import textlector.composeapp.generated.resources.settings_storage_delete_in_use
import textlector.composeapp.generated.resources.settings_storage_delete_text
import textlector.composeapp.generated.resources.settings_storage_delete_title
import textlector.composeapp.generated.resources.settings_storage_empty
import textlector.composeapp.generated.resources.settings_storage_group_voices
import textlector.composeapp.generated.resources.settings_storage_hint
import textlector.composeapp.generated.resources.settings_storage_in_use
import textlector.composeapp.generated.resources.settings_storage_piper_summary
import textlector.composeapp.generated.resources.settings_storage_size_gb
import textlector.composeapp.generated.resources.settings_storage_supertonic_summary
import textlector.composeapp.generated.resources.settings_storage_total
import textlector.composeapp.generated.resources.settings_voice_size

@Composable
fun StorageSettingsScreenRoot(
    onBack: () -> Unit,
    viewModel: StorageSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StorageSettingsScreen(state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
private fun StorageSettingsScreen(
    state: StorageSettingsState,
    onIntent: (StorageSettingsIntent) -> Unit,
    onBack: () -> Unit,
) {
    SettingsScaffold(title = stringResource(Res.string.settings_category_storage), onBack = onBack) {
        if (!state.isLoading) {
            StorageSummary(state)
            if (state.isEmpty) {
                Text(
                    text = stringResource(Res.string.settings_storage_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            } else {
                StoredVoices(state, onIntent)
            }
        }
    }

    state.pendingDelete?.let { item ->
        DeleteDialog(
            item = item,
            onConfirm = { onIntent(StorageSettingsIntent.ConfirmDelete) },
            onDismiss = { onIntent(StorageSettingsIntent.CancelDelete) },
        )
    }
}

@Composable
private fun StorageSummary(state: StorageSettingsState) {
    SettingsGroup {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(Res.string.settings_storage_total),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = storageSize(state.totalBytes),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (state.totalBytes > 0) {
                Spacer(Modifier.height(12.dp))
                StorageBar(supertonicBytes = state.supertonicBytes, piperBytes = state.piperBytes)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (state.supertonicBytes > 0) {
                        LegendItem(
                            color = MaterialTheme.colorScheme.primary,
                            label = stringResource(Res.string.settings_engine_supertonic_title),
                            bytes = state.supertonicBytes
                        )
                    }
                    if (state.piperBytes > 0) {
                        LegendItem(
                            color = MaterialTheme.colorScheme.secondary,
                            label = stringResource(Res.string.settings_engine_piper_title),
                            bytes = state.piperBytes
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.settings_storage_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StorageBar(supertonicBytes: Long, piperBytes: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (supertonicBytes > 0) {
            Box(
                Modifier
                    .weight(supertonicBytes.toFloat())
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
        if (piperBytes > 0) {
            Box(
                Modifier
                    .weight(piperBytes.toFloat())
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.secondary)
            )
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, bytes: Long) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label · ${storageSize(bytes)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StoredVoices(
    state: StorageSettingsState,
    onIntent: (StorageSettingsIntent) -> Unit,
) {
    SettingsGroup(title = stringResource(Res.string.settings_storage_group_voices)) {
        state.supertonic?.let { item ->
            StorageRow(
                title = itemTitle(item),
                summary = stringResource(Res.string.settings_storage_supertonic_summary, storageSize(item.bytes)),
                inUse = item.inUse,
                onDelete = { onIntent(StorageSettingsIntent.RequestDelete(item)) }
            )
        }
        state.piperVoices.forEachIndexed { index, item ->
            if (index > 0 || state.supertonic != null) SettingsDivider()
            val language = PiperVoices.findById(item.voiceId)?.language
            StorageRow(
                title = itemTitle(item),
                summary = stringResource(
                    Res.string.settings_storage_piper_summary,
                    language?.let { languageName(it) } ?: "",
                    storageSize(item.bytes)
                ),
                inUse = item.inUse,
                onDelete = { onIntent(StorageSettingsIntent.RequestDelete(item)) }
            )
        }
    }
}

@Composable
private fun StorageRow(
    title: String,
    summary: String,
    inUse: Boolean,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (inUse) InUseBadge()
            }
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                painter = painterResource(Res.drawable.ic_delete),
                contentDescription = stringResource(Res.string.action_delete),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun InUseBadge() {
    Text(
        text = stringResource(Res.string.settings_storage_in_use),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 6.dp, vertical = 1.dp)
    )
}

@Composable
private fun DeleteDialog(
    item: StorageItem,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val freed = stringResource(Res.string.settings_storage_delete_text, storageSize(item.bytes))
    val text = if (item.inUse) {
        freed + "\n\n" + stringResource(Res.string.settings_storage_delete_in_use)
    } else {
        freed
    }
    LectorConfirmDialog(
        title = stringResource(Res.string.settings_storage_delete_title, itemTitle(item)),
        text = text,
        confirmText = stringResource(Res.string.action_delete),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        destructive = true,
    )
}

private fun itemTitle(item: StorageItem): String = when (item) {
    is StorageItem.Supertonic -> "Supertonic"
    is StorageItem.Piper -> PiperVoices.findById(item.voiceId)?.name ?: item.voiceId
}

@Composable
private fun storageSize(bytes: Long): String {
    val megabytes = bytes / 1_000_000
    if (megabytes < 1000) return stringResource(Res.string.settings_voice_size, megabytes.toInt())
    val tenthsOfGigabyte = (bytes / 100_000_000).toInt()
    return stringResource(Res.string.settings_storage_size_gb, tenthsOfGigabyte / 10, tenthsOfGigabyte % 10)
}