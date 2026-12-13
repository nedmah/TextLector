package com.nedmah.textlector.domain.parser

import com.nedmah.textlector.common.platform.file.decodeWithCharset

object TextDecoder {
    private val UTF8_BOM = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
    private val UTF16LE_BOM = byteArrayOf(0xFF.toByte(), 0xFE.toByte())
    private val UTF16BE_BOM = byteArrayOf(0xFE.toByte(), 0xFF.toByte())

    // Windows Notepad "Unicode" = UTF-16LE
    // old Russian txt files are usually windows-1251.
    fun decode(bytes: ByteArray): String = when {
        bytes.startsWith(UTF8_BOM) -> decodeUtf8OrCp1251(bytes.copyOfRange(UTF8_BOM.size, bytes.size))
        bytes.startsWith(UTF16LE_BOM) -> decodeUtf16(bytes, start = UTF16LE_BOM.size, littleEndian = true)
        bytes.startsWith(UTF16BE_BOM) -> decodeUtf16(bytes, start = UTF16BE_BOM.size, littleEndian = false)
        else -> decodeUtf8OrCp1251(bytes)
    }

    // valid UTF-8 is never a misread windows-1251 file, so strict UTF-8 goes first
    private fun decodeUtf8OrCp1251(bytes: ByteArray): String =
        try {
            bytes.decodeToString(throwOnInvalidSequence = true)
        } catch (e: CharacterCodingException) {
            bytes.decodeWithCharset("windows-1251")
        }

    // Kotlin strings are UTF-16 already: surrogate pairs survive as two chars; a trailing odd byte is dropped
    private fun decodeUtf16(bytes: ByteArray, start: Int, littleEndian: Boolean): String {
        val chars = CharArray((bytes.size - start) / 2) { i ->
            val first = bytes[start + 2 * i].toInt() and 0xFF
            val second = bytes[start + 2 * i + 1].toInt() and 0xFF
            val code = if (littleEndian) (second shl 8) or first else (first shl 8) or second
            code.toChar()
        }
        return chars.concatToString()
    }

    private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
        size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }

}