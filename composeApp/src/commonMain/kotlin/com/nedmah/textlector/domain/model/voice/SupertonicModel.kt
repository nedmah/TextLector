package com.nedmah.textlector.domain.model.voice

data class SupertonicModelPaths(
    val durationPredictor: String,
    val textEncoder: String,
    val vectorEstimator: String,
    val vocoder: String,
    val ttsJson: String,
    val unicodeIndexer: String,
    val voiceStyle: String,
)

object SupertonicModel {
    const val DIR_NAME = "supertonic3"
    const val LEGACY_DIR_NAME = "supertonic" // supertonic-kmp storage, app <= 1.3.0
    const val NUM_STEPS = 6

    private const val HF_BASE =
        "https://huggingface.co/csukuangfj2/sherpa-onnx-supertonic-3-tts-int8-2026-05-11/resolve/main"

    data class ModelFile(
        val name: String,
        val approxSizeBytes: Long
    ) {
        val url: String get() = "$HF_BASE/$name"
    }

    private val durationPredictor = ModelFile("duration_predictor.int8.onnx", 3_700_000)
    private val textEncoder = ModelFile("text_encoder.int8.onnx", 36_400_000)
    private val vectorEstimator = ModelFile("vector_estimator.int8.onnx", 78_400_000)
    private val vocoder = ModelFile("vocoder.int8.onnx", 26_000_000)
    private val ttsJson = ModelFile("tts.json", 8_250)
    private val unicodeIndexer = ModelFile("unicode_indexer.bin", 262_000)
    private val voiceStyle = ModelFile("voice.bin", 517_000)

    val files = listOf(
        durationPredictor, textEncoder, vectorEstimator, vocoder,
        ttsJson, unicodeIndexer, voiceStyle,
    )

    val totalBytes: Long = files.sumOf { it.approxSizeBytes }

    fun paths(dir: String) = SupertonicModelPaths(
        durationPredictor = "$dir/${durationPredictor.name}",
        textEncoder = "$dir/${textEncoder.name}",
        vectorEstimator = "$dir/${vectorEstimator.name}",
        vocoder = "$dir/${vocoder.name}",
        ttsJson = "$dir/${ttsJson.name}",
        unicodeIndexer = "$dir/${unicodeIndexer.name}",
        voiceStyle = "$dir/${voiceStyle.name}",
    )

    val languages = listOf(
        "ar", "bg", "cs", "da", "de", "el", "en", "es", "et", "fi", "fr", "hi", "hr", "hu", "id", "it",
        "ja", "ko", "lt", "lv", "nl", "pl", "pt", "ro", "ru", "sk", "sl", "sv", "tr", "uk", "vi",
    )

    val styles = (1..5).map { "F$it" } + (1..5).map { "M$it" }

    // voice.bin speakers are sorted by style name: F1..F5 -> 0..4, M1..M5 -> 5..9
    fun speakerId(style: String): Int = styles.indexOf(style).coerceAtLeast(0)

    fun gender(style: String): VoiceGender =
        if (style.startsWith("M")) VoiceGender.MALE else VoiceGender.FEMALE

    fun defaultStyle(gender: VoiceGender): String =
        if (gender == VoiceGender.MALE) "M1" else "F1"
}