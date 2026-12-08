package com.nedmah.textlector.ui.presentation.settings.voice.language

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nedmah.textlector.common.platform.util.languageName
import com.nedmah.textlector.ui.presentation.settings.components.SettingsDivider
import com.nedmah.textlector.ui.presentation.settings.components.SettingsGroup
import com.nedmah.textlector.ui.presentation.settings.components.SettingsScaffold
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceSettingsIntent
import com.nedmah.textlector.ui.presentation.settings.voice.VoiceSettingsViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import textlector.composeapp.generated.resources.Res
import textlector.composeapp.generated.resources.ic_search
import textlector.composeapp.generated.resources.ic_success
import textlector.composeapp.generated.resources.settings_language_not_found
import textlector.composeapp.generated.resources.settings_language_search
import textlector.composeapp.generated.resources.settings_reading_language

private data class LanguageEntry(
    val code: String,
    val endonym: String,
    val localizedName: String,
)

@Composable
fun LanguagePickerScreenRoot(
    onBack: () -> Unit,
    viewModel: VoiceSettingsViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LanguagePickerScreen(
        languages = state.languages,
        selected = state.language,
        onSelect = { code ->
            viewModel.onIntent(VoiceSettingsIntent.SetLanguage(code))
            onBack()
        },
        onBack = onBack,
    )
}

@Composable
private fun LanguagePickerScreen(
    languages: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
) {

    val uiLanguage = Locale.current.language
    val entries = remember(languages, uiLanguage) {
        languages
            .map { LanguageEntry(it, languageName(it), languageName(it, uiLanguage)) }
            .sortedBy { it.localizedName.lowercase() }
    }

    var query by rememberSaveable { mutableStateOf("") }
    val visible = remember(entries, query) {
        val q = query.trim()
        if (q.isEmpty()) entries
        else entries.filter {
            it.endonym.contains(q, ignoreCase = true) ||
                    it.localizedName.contains(q, ignoreCase = true) ||
                    it.code.equals(q, ignoreCase = true)
        }
    }

    SettingsScaffold(title = stringResource(Res.string.settings_reading_language), onBack = onBack) {
        LanguageSearchField(query = query, onQueryChange = { query = it })

        if (visible.isEmpty() && entries.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.settings_language_not_found),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        } else if (visible.isNotEmpty()) {
            SettingsGroup {
                visible.forEachIndexed { index, entry ->
                    if (index > 0) SettingsDivider()
                    LanguageRow(
                        entry = entry,
                        isSelected = entry.code == selected,
                        onClick = { onSelect(entry.code) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageSearchField(query: String, onQueryChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(
            stringResource(Res.string.settings_language_search),
            style = MaterialTheme.typography.bodyMedium
        ) },
        leadingIcon = {
            Icon(
                painter = painterResource(Res.drawable.ic_search),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun LanguageRow(
    entry: LanguageEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.endonym,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!entry.localizedName.equals(entry.endonym, ignoreCase = true)) {
                Text(
                    text = entry.localizedName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (isSelected) {
            Icon(
                painter = painterResource(Res.drawable.ic_success),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}