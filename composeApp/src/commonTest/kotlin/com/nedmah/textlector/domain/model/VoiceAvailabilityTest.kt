package com.nedmah.textlector.domain.model

import com.nedmah.textlector.domain.model.voice.SupertonicModel
import com.nedmah.textlector.domain.model.voice.VoiceAvailability
import com.nedmah.textlector.domain.model.voice.VoiceChoice
import com.nedmah.textlector.domain.model.voice.VoiceGender
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VoiceAvailabilityTest {

    @Test
    fun voicesForListsSupertonicThenPiperThenSystem() {
        val voices = VoiceAvailability(systemLanguages = setOf("ru")).voicesFor("ru")
        val expected = SupertonicModel.styles.map { VoiceChoice.Supertonic(it) } + listOf(
            VoiceChoice.Piper("ru_RU-ruslan-medium"),
            VoiceChoice.Piper("ru_RU-irina-medium"),
            VoiceChoice.System,
        )
        assertEquals(expected, voices)
    }

    @Test
    fun systemVoiceOnlyForInstalledLanguages() {
        val availability = VoiceAvailability(systemLanguages = setOf("th"))
        assertEquals(listOf(VoiceChoice.System), availability.voicesFor("th"))
        assertFalse(VoiceChoice.System in availability.voicesFor("kk"))
        assertFalse(availability.canSpeak(VoiceChoice.System, "kk"))
    }

    @Test
    fun readingLanguagesIncludeAllEngines() {
        val languages = VoiceAvailability(systemLanguages = setOf("th")).readingLanguages()
        assertTrue("kk" in languages)
        assertTrue("ja" in languages)
        assertTrue("th" in languages)
        assertEquals(languages.distinct(), languages)
    }

    @Test
    fun pickKeepsCurrentVoiceWhenItCanSpeak() {
        val current = VoiceChoice.Supertonic("F3")
        assertEquals(current, VoiceAvailability(supertonicReady = true).pickVoice("de", current))
    }

    @Test
    fun pickFallsBackToDownloadedPiperWithSameGender() {
        val availability = VoiceAvailability(
            downloadedPiperIds = setOf("kk_KZ-iseke-x_low", "kk_KZ-raya-x_low"),
            supertonicReady = true,
        )
        assertEquals(
            VoiceChoice.Piper("kk_KZ-iseke-x_low"),
            availability.pickVoice("kk", VoiceChoice.Supertonic("M2")),
        )
        assertEquals(
            VoiceChoice.Piper("kk_KZ-raya-x_low"),
            availability.pickVoice("kk", VoiceChoice.Supertonic("F1")),
        )
    }

    @Test
    fun pickPrefersSameEngineOverGender() {
        val availability = VoiceAvailability(
            systemLanguages = setOf("de"),
            downloadedPiperIds = setOf("de_DE-kerstin-low"),
            supertonicReady = true,
        )
        assertEquals(
            VoiceChoice.Piper("de_DE-kerstin-low"),
            availability.pickVoice("de", VoiceChoice.Piper("de_DE-thorsten-medium")),
        )
    }

    @Test
    fun pickUsesPreferredGenderWhenCurrentIsFallback() {
        val availability = VoiceAvailability(supertonicReady = true)
        assertEquals(
            VoiceChoice.Supertonic("M1"),
            availability.pickVoice(
                language = "ja",
                current = VoiceChoice.Piper("en_US-lessac-medium"),
                preferredGender = VoiceGender.MALE,
            ),
        )
    }

    @Test
    fun pickFromSystemPrefersBestEngine() {
        val availability = VoiceAvailability(systemLanguages = setOf("ru"), supertonicReady = true)
        assertEquals(VoiceChoice.Supertonic("F1"), availability.pickVoice("ja", VoiceChoice.System))
    }

    @Test
    fun pickReturnsNullWhenNothingCanSpeak() {
        assertNull(VoiceAvailability().pickVoice("kk", VoiceChoice.Supertonic("F1")))
    }
}
