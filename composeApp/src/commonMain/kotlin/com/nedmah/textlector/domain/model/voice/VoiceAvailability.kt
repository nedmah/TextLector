package com.nedmah.textlector.domain.model.voice

private val ENGINE_PRIORITY = listOf(
    TtsEngineType.SUPERTONIC,
    TtsEngineType.PIPER,
    TtsEngineType.SYSTEM,
)

data class VoiceAvailability(
    val systemLanguages: Set<String> = emptySet(),
    val downloadedPiperIds: Set<String> = emptySet(),
    val supertonicReady: Boolean = false,
) {

    fun readingLanguages(): List<String> =
        (PiperVoices.all.map { it.language } + SupertonicModel.languages + systemLanguages)
            .distinct()
            .sorted()

    fun voicesFor(language: String): List<VoiceChoice> = buildList {
        if (language in SupertonicModel.languages) {
            SupertonicModel.styles.forEach { add(VoiceChoice.Supertonic(it)) }
        }
        PiperVoices.all
            .filter { it.language == language }
            .forEach { add(VoiceChoice.Piper(it.id)) }
        if (language in systemLanguages) add(VoiceChoice.System)
    }

    fun isReady(voice: VoiceChoice): Boolean = when (voice) {
        VoiceChoice.System -> true
        is VoiceChoice.Piper -> voice.modelId in downloadedPiperIds
        is VoiceChoice.Supertonic -> supertonicReady
    }

    fun canSpeak(voice: VoiceChoice, language: String): Boolean =
        isReady(voice) && when (voice) {
            VoiceChoice.System -> language in systemLanguages
            else -> voice.supports(language)
        }

    fun pickVoice(
        language: String,
        current: VoiceChoice,
        preferredGender: VoiceGender? = current.gender,
    ): VoiceChoice? {
        if (canSpeak(current, language)) return current
        return voicesFor(language)
            .filter { canSpeak(it, language) }
            .minWithOrNull(
                compareBy<VoiceChoice>(
                    { it.engine != current.engine },
                    { preferredGender != null && it.gender != preferredGender },
                    { ENGINE_PRIORITY.indexOf(it.engine) },
                )
            )
    }
}