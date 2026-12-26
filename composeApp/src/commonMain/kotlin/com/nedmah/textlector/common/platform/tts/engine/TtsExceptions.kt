package com.nedmah.textlector.common.platform.tts.engine

class VoiceNotReadyException : IllegalStateException("The selected voice is not downloaded or not loaded")

// model is loaded but produced no samples
class EmptyAudioException : IllegalStateException("The engine returned no audio")