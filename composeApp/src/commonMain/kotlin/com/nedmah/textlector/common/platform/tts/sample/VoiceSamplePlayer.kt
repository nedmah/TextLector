package com.nedmah.textlector.common.platform.tts.sample

import kotlinx.coroutines.flow.StateFlow

interface VoiceSamplePlayer {

    val playingId: StateFlow<String?>

    fun play(id: String, bytes: ByteArray)

    fun stop()
}