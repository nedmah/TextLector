package com.nedmah.textlector.common.platform.tts.sample

import kotlinx.coroutines.flow.StateFlow

interface VoiceSamplePlayer {

    val playing: StateFlow<PlayingSample?>

    fun play(id: String, bytes: ByteArray)

    fun stop()
}