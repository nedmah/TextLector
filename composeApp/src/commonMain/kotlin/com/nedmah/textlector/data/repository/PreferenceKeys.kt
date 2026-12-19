package com.nedmah.textlector.data.repository

object PreferenceKeys {
    const val VOICE_GENDER = "voice_gender"
    const val PLAYBACK_SPEED = "playback_speed"
    const val PARAGRAPH_PAUSE_MS = "paragraph_pause_ms"
    const val FOLLOW_TEXT = "follow_text"
    const val KEEP_SCREEN_ON = "keep_screen_on"
    const val FONT_SIZE = "font_size"
    const val DARK_MODE = "dark_mode" // legacy, kept in sync for rollbacks
    const val THEME_MODE = "theme_mode"
    const val LANGUAGE = "language"
    const val ENGINE_TYPE = "engine_type"
    const val FINISHED_DOCUMENTS = "finished_documents_count"
    private const val VOICE_PREFIX = "voice."
    const val WELCOME_DOCUMENT_ADDED = "welcome_document_added"

    fun voiceFor(language: String): String = VOICE_PREFIX + language
}

internal object PreferenceDefaults {
    const val LANGUAGE = "en"
    const val PLAYBACK_SPEED = 1f
    const val FONT_SIZE = 16
    const val PARAGRAPH_PAUSE_MS = 0
    const val FOLLOW_TEXT = true
    const val KEEP_SCREEN_ON = false
}