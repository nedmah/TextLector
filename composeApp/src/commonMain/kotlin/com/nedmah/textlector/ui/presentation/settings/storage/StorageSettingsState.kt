package com.nedmah.textlector.ui.presentation.settings.storage

import androidx.compose.runtime.Immutable

@Immutable
data class StorageSettingsState(
    val isLoading: Boolean = true,
    val supertonic: StorageItem.Supertonic? = null,
    val piperVoices: List<StorageItem.Piper> = emptyList(),
    val supertonicBytes: Long = 0L,
    val piperBytes: Long = 0L, // voices + shared data
    val pendingDelete: StorageItem? = null,
) {
    val totalBytes: Long get() = supertonicBytes + piperBytes
    val isEmpty: Boolean get() = supertonic == null && piperVoices.isEmpty()
}

sealed interface StorageItem {
    val bytes: Long
    val inUse: Boolean // the selected voice for the current reading language

    data class Supertonic(
        override val bytes: Long,
        override val inUse: Boolean,
    ) : StorageItem

    data class Piper(
        val voiceId: String,
        override val bytes: Long,
        override val inUse: Boolean,
    ) : StorageItem
}