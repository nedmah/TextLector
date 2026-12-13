package com.nedmah.textlector.ui.presentation.settings.storage

sealed interface StorageSettingsIntent {
    data class RequestDelete(val item: StorageItem) : StorageSettingsIntent
    data object ConfirmDelete : StorageSettingsIntent
    data object CancelDelete : StorageSettingsIntent
}