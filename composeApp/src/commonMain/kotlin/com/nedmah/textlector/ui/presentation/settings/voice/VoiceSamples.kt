package com.nedmah.textlector.ui.presentation.settings.voice

import com.nedmah.textlector.domain.model.voice.VoiceChoice

internal object VoiceSamples {
    private const val DIR = "files/voice_samples"
    private val SUPERTONIC_LANGUAGES = setOf("en", "ru")
    private const val FALLBACK_LANGUAGE = "en"

    fun pathFor(voice: VoiceChoice, readingLanguage: String): String? = when (voice) {
        VoiceChoice.System -> null
        is VoiceChoice.Piper -> "$DIR/piper/${voice.modelId}.mp3"
        is VoiceChoice.Supertonic -> {
            val language = readingLanguage.takeIf { it in SUPERTONIC_LANGUAGES } ?: FALLBACK_LANGUAGE
            "$DIR/supertonic/${voice.style}_$language.mp3"
        }
    }
}