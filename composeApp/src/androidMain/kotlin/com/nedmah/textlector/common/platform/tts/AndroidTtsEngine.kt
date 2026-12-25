package com.nedmah.textlector.common.platform.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.nedmah.textlector.common.platform.logging.CrashReporter
import com.nedmah.textlector.domain.model.document.Paragraph
import com.nedmah.textlector.domain.model.voice.VoiceRequest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

class AndroidTtsEngine(
    private val context: Context
) : SystemTtsEngine {

    companion object {
        private const val UTTERANCE_ID = "lector_utterance"
        private val INIT_TIMEOUT = 3000.milliseconds
    }

    private var tts: TextToSpeech? = null
    private var isReady : Boolean = false
    private val initResult = CompletableDeferred<Boolean>()
    private var paragraphs: List<Paragraph> = emptyList()

    @Volatile
    private var language: String? = null

    init {
        tts = try {
            TextToSpeech(context) { status ->
                val success = status == TextToSpeech.SUCCESS
                if (success) {
                    isReady = true
                    applyLanguage()
                }
                initResult.complete(success)
            }
        } catch (e: SecurityException) {
            // some firmwares refuse binding to the TTS service
            CrashReporter.log("System TTS bind refused: ${e.message}", tag = "AndroidTts")
            initResult.complete(false)
            null
        }
    }

    override suspend fun availableLanguages(): Set<String> {
        val ready = withTimeoutOrNull(INIT_TIMEOUT) { initResult.await() } ?: false
        if (!ready) return emptySet()
        return withContext(Dispatchers.IO) {
            runCatching { tts?.availableLanguages.orEmpty() }
                .getOrDefault(emptySet())
                .mapNotNull { it.twoLetterLanguage() }
                .toSet()
        }
    }

    override suspend fun loadVoice(request: VoiceRequest) {
        if (request.language == language) return
        language = request.language
        if (isReady) applyLanguage()
    }


    override fun setPlaylist(paragraphs: List<Paragraph>) {
        this.paragraphs = paragraphs
    }

    override suspend fun speak(index: Int, speed: Float) {
        val ready = withTimeoutOrNull(INIT_TIMEOUT) { initResult.await() } ?: false
        check(ready) { "System TTS is not available" }

        val text = paragraphs.getOrNull(index)?.text ?: return

        suspendCancellableCoroutine { cont ->
            tts?.setSpeechRate(speed)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { cont.resume(Unit) }
                override fun onError(utteranceId: String?) { cont.resume(Unit) }
            })
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)

            cont.invokeOnCancellation { tts?.stop() }
        }
    }

    override fun stop() { tts?.stop() }

    override fun shutdown() {
        tts?.shutdown()
        tts = null
        isReady = false
    }

    private fun applyLanguage() {
        val engine = tts ?: return
        val locale = language?.let(Locale::forLanguageTag) ?: Locale.getDefault()
        if (engine.setLanguage(locale) < TextToSpeech.LANG_AVAILABLE) {
            CrashReporter.log("System TTS has no '$language', using device locale", tag = "AndroidTts")
            engine.language = Locale.getDefault()
        }
    }

    private val iso3ToIso2: Map<String, String> by lazy {
        Locale.getAvailableLocales()
            .mapNotNull { locale -> runCatching { locale.isO3Language to locale.language }.getOrNull() }
            .toMap()
    }

    private fun Locale.twoLetterLanguage(): String? {
        val code = toLanguageTag().substringBefore('-').ifEmpty { return null }
        return if (code.length == 3) iso3ToIso2[code] ?: code else code
    }

}