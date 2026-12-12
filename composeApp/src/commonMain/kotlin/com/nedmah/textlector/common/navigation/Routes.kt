package com.nedmah.textlector.common.navigation

import kotlinx.serialization.Serializable

@Serializable
data object ImportRoute

@Serializable
data class ReaderRoute(val documentId: String)

@Serializable
data object LibraryRoute

@Serializable
data object SettingsRoute

@Serializable
data object SettingsGraph

@Serializable
data object VoiceSettingsRoute

@Serializable
data object ReadingSettingsRoute

@Serializable
data object AppearanceSettingsRoute

@Serializable
data object LanguagePickerRoute

@Serializable
data object StorageSettingsRoute

@Serializable
data object AboutSettingsRoute