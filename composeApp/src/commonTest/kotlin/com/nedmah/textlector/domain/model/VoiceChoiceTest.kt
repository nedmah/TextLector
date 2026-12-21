package com.nedmah.textlector.domain.model

import com.nedmah.textlector.domain.model.voice.TtsEngineType.PIPER
import com.nedmah.textlector.domain.model.voice.TtsEngineType.SUPERTONIC
import com.nedmah.textlector.domain.model.voice.TtsEngineType.SYSTEM
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.domain.model.voice.VoiceGender.FEMALE
import com.nedmah.textlector.domain.model.voice.VoiceGender.MALE
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VoiceChoiceTest {

    @Test
    fun encodeDecodeRoundTrip() {
        listOf(
            VoiceChoice.System,
            VoiceChoice.Piper("ru_RU-irina-medium"),
            VoiceChoice.Supertonic("M3"),
        ).forEach { assertEquals(it, VoiceChoice.decode(it.encode())) }
    }

    @Test
    fun decodeRejectsUnknownValues() {
        assertNull(VoiceChoice.decode(null))
        assertNull(VoiceChoice.decode("garbage"))
        assertNull(VoiceChoice.decode("piper:missing-voice"))
        assertNull(VoiceChoice.decode("supertonic:X9"))
    }

    @Test
    fun savedVoiceWinsWhenItSupportsLanguage() {
        assertEquals(
            VoiceChoice.Supertonic("F3"),
            VoiceChoice.resolve("ja", VoiceChoice.Supertonic("F3"), PIPER, MALE)
        )
    }

    @Test
    fun savedVoiceOfAnotherLanguageIsIgnored() {
        assertEquals(
            VoiceChoice.Piper("en_US-ryan-medium"),
            VoiceChoice.resolve("en", VoiceChoice.Piper("ru_RU-irina-medium"), PIPER, MALE)
        )
    }

    @Test
    fun legacyPreferencesResolveAsBefore() {
        assertEquals(VoiceChoice.Piper("ru_RU-ruslan-medium"), VoiceChoice.resolve("ru", null, PIPER, MALE))
        assertEquals(VoiceChoice.Piper("ru_RU-irina-medium"), VoiceChoice.resolve("ru", null, PIPER, FEMALE))
        assertEquals(VoiceChoice.Piper("en_US-ryan-medium"), VoiceChoice.resolve("en", null, PIPER, MALE))
        assertEquals(VoiceChoice.Piper("en_US-lessac-medium"), VoiceChoice.resolve("ja", null, PIPER, MALE))
        assertEquals(VoiceChoice.Supertonic("M1"), VoiceChoice.resolve("ru", null, SUPERTONIC, MALE))
        assertEquals(VoiceChoice.System, VoiceChoice.resolve("ru", null, SYSTEM, FEMALE))
    }
}