package com.nedmah.textlector.domain.model

private const val SYSTEM_KEY = "system"
private const val PIPER_PREFIX = "piper:"
private const val SUPERTONIC_PREFIX = "supertonic:"

sealed interface VoiceChoice {

    companion object {
        fun decode(value: String?): VoiceChoice? = when {
            value == null -> null
            value == SYSTEM_KEY -> System
            value.startsWith(PIPER_PREFIX) ->
                value.removePrefix(PIPER_PREFIX)
                    .takeIf { VoiceRegistry.findById(it) != null }
                    ?.let(::Piper)

            value.startsWith(SUPERTONIC_PREFIX) ->
                value.removePrefix(SUPERTONIC_PREFIX)
                    .takeIf { it in SupertonicModel.styles }
                    ?.let(::Supertonic)

            else -> null
        }

        fun resolve(
            language: String,
            saved: VoiceChoice?,
            lastEngine: TtsEngineType,
            lastGender: VoiceGender,
        ): VoiceChoice =
            saved?.takeIf { it.supports(language) } ?: when (lastEngine) {
                TtsEngineType.SYSTEM -> System
                TtsEngineType.PIPER -> Piper(VoiceRegistry.resolve(language, lastGender).id)
                TtsEngineType.SUPERTONIC -> Supertonic(SupertonicModel.defaultStyle(lastGender))
            }
    }

    val engine: TtsEngineType

    data object System : VoiceChoice {
        override val engine = TtsEngineType.SYSTEM
    }

    data class Piper(val modelId: String) : VoiceChoice {
        override val engine = TtsEngineType.PIPER
    }

    data class Supertonic(val style: String) : VoiceChoice {
        override val engine = TtsEngineType.SUPERTONIC
    }

    val gender: VoiceGender?
        get() = when (this) {
            System -> null
            is Piper -> VoiceRegistry.findById(modelId)?.gender
            is Supertonic -> SupertonicModel.gender(style)
        }

    fun supports(language: String): Boolean = when (this) {
        System -> true
        is Piper -> VoiceRegistry.findById(modelId)?.language == language
        is Supertonic -> language in SupertonicModel.languages
    }

    fun encode(): String = when (this) {
        System -> SYSTEM_KEY
        is Piper -> PIPER_PREFIX + modelId
        is Supertonic -> SUPERTONIC_PREFIX + style
    }

}