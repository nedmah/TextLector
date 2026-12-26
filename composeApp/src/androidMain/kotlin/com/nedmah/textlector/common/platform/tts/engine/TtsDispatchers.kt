package com.nedmah.textlector.common.platform.tts.engine

import android.os.Process
import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import java.util.concurrent.Executors

/**
 * Model loading and synthesis. ONNX creates its worker threads while the model is built,
 * and they inherit priority, so loading must run here too
 */
internal val SynthesisDispatcher: ExecutorCoroutineDispatcher =
    singleThreadDispatcher("tts-synthesis", Process.THREAD_PRIORITY_DEFAULT)

/** Writing samples to AudioTrack: little CPU, but must never be starved by synthesis */
internal val AudioOutputDispatcher: ExecutorCoroutineDispatcher =
    singleThreadDispatcher("tts-audio-output", Process.THREAD_PRIORITY_AUDIO)

private fun singleThreadDispatcher(name: String, priority: Int): ExecutorCoroutineDispatcher =
    Executors.newSingleThreadExecutor { runnable ->
        Thread({
            Process.setThreadPriority(priority)
            runnable.run()
        }, name)
    }.asCoroutineDispatcher()