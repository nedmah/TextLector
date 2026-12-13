package com.nedmah.textlector.common.platform.tts

class VoiceNotReadyException : IllegalStateException("The selected voice is not downloaded or not loaded")

// model is loaded but produced no samples
class EmptyAudioException : IllegalStateException("The engine returned no audio")

// "* * *", "—", "...": engines produce no audio for these, so playback skips them
internal fun String.hasSpeakableText(): Boolean = any { it.isLetterOrDigit() }