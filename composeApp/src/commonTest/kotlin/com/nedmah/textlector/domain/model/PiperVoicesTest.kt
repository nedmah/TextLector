package com.nedmah.textlector.domain.model

import com.nedmah.textlector.domain.model.voice.PiperVoices
import com.nedmah.textlector.domain.model.voice.VoiceGender
import kotlin.test.Test
import kotlin.test.assertEquals

class PiperVoicesTest {

    @Test
    fun legacyVoicesAreUnchanged() {
        val ruslan = PiperVoices.getById("ru_RU-ruslan-medium")
        assertEquals("Ruslan (RU)", ruslan.displayName)
        assertEquals("ru", ruslan.language)
        assertEquals(VoiceGender.MALE, ruslan.gender)
        assertEquals(
            "https://huggingface.co/csukuangfj/vits-piper-ru_RU-ruslan-medium/resolve/main/ru_RU-ruslan-medium.onnx",
            ruslan.onnxUrl
        )
        assertEquals(
            "https://huggingface.co/csukuangfj/vits-piper-ru_RU-ruslan-medium/resolve/main/tokens.txt",
            ruslan.tokensUrl
        )
        assertEquals("ru_RU-ruslan-medium.onnx", ruslan.onnxFileName)
        assertEquals("vits-piper-ru_RU-ruslan-medium", ruslan.modelDirName)
        assertEquals(63_000_000L, ruslan.sizeBytes)

        val lessac = PiperVoices.getById("en_US-lessac-medium")
        assertEquals("Lessac (EN)", lessac.displayName)
        assertEquals("en", lessac.language)
        assertEquals("vits-piper-en_US-lessac-medium", lessac.modelDirName)
    }

    @Test
    fun idsAreUnique() {
        val ids = PiperVoices.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun atMostOneVoicePerLanguageAndGender() {
        val keys = PiperVoices.all.map { it.language to it.gender }
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun languageMatchesModelPrefix() {
        PiperVoices.all
            .filter { it.id != "no_NO-talesyntese-medium" }
            .forEach { assertEquals(it.id.substringBefore('_'), it.language, it.id) }
    }
}