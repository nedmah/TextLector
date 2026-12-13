package com.nedmah.textlector.domain.parser

import kotlin.test.Test
import kotlin.test.assertEquals

class TextDecoderTest {

    private val text = "Привет, мир! 👋"

    @Test
    fun plainUtf8() {
        assertEquals(text, TextDecoder.decode(text.encodeToByteArray()))
    }

    @Test
    fun utf8WithBomDropsBom() {
        val bytes =
            byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + text.encodeToByteArray()
        assertEquals(text, TextDecoder.decode(bytes))
    }

    @Test
    fun utf16LittleEndianWithBom() {
        val bytes = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + text.toUtf16(littleEndian = true)
        assertEquals(text, TextDecoder.decode(bytes))
    }

    @Test
    fun utf16BigEndianWithBom() {
        val bytes = byteArrayOf(0xFE.toByte(), 0xFF.toByte()) + text.toUtf16(littleEndian = false)
        assertEquals(text, TextDecoder.decode(bytes))
    }

    @Test
    fun utf16TrailingOddByteIsDropped() {
        val bytes = byteArrayOf(
            0xFF.toByte(),
            0xFE.toByte()
        ) + "ok".toUtf16(littleEndian = true) + byteArrayOf(0x41)
        assertEquals("ok", TextDecoder.decode(bytes))
    }

    private fun String.toUtf16(littleEndian: Boolean): ByteArray =
        flatMap { char ->
            val high = (char.code shr 8).toByte()
            val low = (char.code and 0xFF).toByte()
            if (littleEndian) listOf(low, high) else listOf(high, low)
        }.toByteArray()

    private fun ByteArray.map(transform: (Int) -> Byte): List<Byte> =
        this.map { transform(it.toInt()) }
}