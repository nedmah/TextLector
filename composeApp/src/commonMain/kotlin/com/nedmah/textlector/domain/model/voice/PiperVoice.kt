package com.nedmah.textlector.domain.model.voice

data class PiperModelPaths(
    val onnxPath: String,
    val tokensPath: String,
    val espeakDataPath: String
)

data class PiperVoice(
    val id: String,
    val name: String,
    val displayName: String,
    val language: String,
    val gender: VoiceGender,
    val onnxUrl: String,
    val tokensUrl: String,
    val onnxFileName: String,  // file's name on the disk
    val modelDirName: String,  // folder in filesDir
    val sizeBytes: Long
)

object PiperVoices {
    private const val HF_BASE = "https://huggingface.co/csukuangfj"
    const val ESPEAK_DATA_URL =
        "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/espeak-ng-data.tar.bz2"

    private const val FALLBACK_ID = "en_US-lessac-medium"
    private const val SIZE_X_LOW = 28_000_000L
    private const val SIZE_MEDIUM = 63_000_000L
    private const val SIZE_HIGH = 114_000_000L

    val all: List<PiperVoice> = listOf(
        piper("ru_RU-ruslan-medium", "Ruslan", VoiceGender.MALE),
        piper("ru_RU-irina-medium", "Irina", VoiceGender.FEMALE),
        piper("en_US-ryan-medium", "Ryan", VoiceGender.MALE),
        piper("en_US-lessac-medium", "Lessac", VoiceGender.FEMALE),

        piper("de_DE-thorsten-medium", "Thorsten", VoiceGender.MALE),
        piper("de_DE-kerstin-low", "Kerstin", VoiceGender.FEMALE),
        piper("fr_FR-tom-medium", "Tom", VoiceGender.MALE),
        piper("fr_FR-siwis-medium", "Siwis", VoiceGender.FEMALE),
        piper("es_ES-davefx-medium", "Davefx", VoiceGender.MALE),
        piper("es_AR-daniela-high", "Daniela", VoiceGender.FEMALE, SIZE_HIGH),
        piper("it_IT-riccardo-x_low", "Riccardo", VoiceGender.MALE, SIZE_X_LOW),
        piper("it_IT-paola-medium", "Paola", VoiceGender.FEMALE),
        piper("pl_PL-darkman-medium", "Darkman", VoiceGender.MALE),
        piper("pl_PL-gosia-medium", "Gosia", VoiceGender.FEMALE),
        piper("pt_BR-faber-medium", "Faber", VoiceGender.MALE),
        piper("nl_BE-rdh-medium", "Rdh", VoiceGender.MALE),
        piper("nl_BE-nathalie-medium", "Nathalie", VoiceGender.FEMALE),
        piper("uk_UA-lada-x_low", "Lada", VoiceGender.FEMALE, SIZE_X_LOW),
        piper("cs_CZ-jirka-medium", "Jirka", VoiceGender.MALE),
        piper("sk_SK-lili-medium", "Lili", VoiceGender.FEMALE),
        piper("hu_HU-imre-medium", "Imre", VoiceGender.MALE),
        piper("hu_HU-anna-medium", "Anna", VoiceGender.FEMALE),
        piper("ro_RO-mihai-medium", "Mihai", VoiceGender.MALE),
        piper("sv_SE-nst-medium", "Nst", VoiceGender.MALE),
        piper("sv_SE-lisa-medium", "Lisa", VoiceGender.FEMALE),
        piper("da_DK-talesyntese-medium", "Talesyntese", VoiceGender.MALE),
        piper("fi_FI-harri-medium", "Harri", VoiceGender.MALE),
        piper("el_GR-rapunzelina-low", "Rapunzelina", VoiceGender.FEMALE),
        piper("tr_TR-dfki-medium", "Dfki", VoiceGender.MALE),
        piper("ar_JO-kareem-medium", "Kareem", VoiceGender.MALE),
        piper("hi_IN-pratham-medium", "Pratham", VoiceGender.MALE),
        piper("hi_IN-priyamvada-medium", "Priyamvada", VoiceGender.FEMALE),
        piper("lv_LV-aivars-medium", "Aivars", VoiceGender.MALE),
        piper("sl_SI-artur-medium", "Artur", VoiceGender.MALE),
        piper("vi_VN-vais1000-medium", "Vais1000", VoiceGender.FEMALE),
        piper("id_ID-news_tts-medium", "News", VoiceGender.MALE),

        piper("ka_GE-natia-medium", "Natia", VoiceGender.FEMALE),
        piper("kk_KZ-iseke-x_low", "Iseke", VoiceGender.MALE, SIZE_X_LOW),
        piper("kk_KZ-raya-x_low", "Raya", VoiceGender.FEMALE, SIZE_X_LOW),
        piper("ca_ES-upc_pau-x_low", "Pau", VoiceGender.MALE, SIZE_X_LOW),
        piper("ca_ES-upc_ona-medium", "Ona", VoiceGender.FEMALE),
        piper("is_IS-steinn-medium", "Steinn", VoiceGender.MALE),
        piper("is_IS-salka-medium", "Salka", VoiceGender.FEMALE),
        piper("fa_IR-amir-medium", "Amir", VoiceGender.MALE),
        piper("ne_NP-chitwan-medium", "Chitwan", VoiceGender.MALE),
        piper("sr_RS-serbski_institut-medium", "Serbski", VoiceGender.MALE),
        piper("sw_CD-lanfrica-medium", "Lanfrica", VoiceGender.MALE),
        piper("cy_GB-gwryw_gogleddol-medium", "Gwryw", VoiceGender.MALE),
        piper("lb_LU-marylux-medium", "Marylux", VoiceGender.FEMALE),
        piper("no_NO-talesyntese-medium", "Talesyntese", VoiceGender.MALE, language = "nb"),
        piper("zh_CN-huayan-medium", "Huayan", VoiceGender.FEMALE),
    )

    fun getById(id: String): PiperVoice = all.first { it.id == id }

    fun findById(id: String): PiperVoice? = all.firstOrNull { it.id == id }

    fun resolve(language: String, gender: VoiceGender): PiperVoice =
        all.firstOrNull { it.language == language && it.gender == gender }
            ?: all.firstOrNull { it.language == language }
            ?: getById(FALLBACK_ID)

    private fun piper(
        id: String,
        name: String,
        gender: VoiceGender,
        sizeBytes: Long = SIZE_MEDIUM,
        language: String = id.substringBefore('_'),
    ): PiperVoice {
        val repo = "vits-piper-$id"
        return PiperVoice(
            id = id,
            name = name,
            displayName = "$name (${id.take(2).uppercase()})",
            language = language,
            gender = gender,
            onnxUrl = "$HF_BASE/$repo/resolve/main/$id.onnx",
            tokensUrl = "$HF_BASE/$repo/resolve/main/tokens.txt",
            onnxFileName = "$id.onnx",
            modelDirName = repo,
            sizeBytes = sizeBytes,
        )
    }
}

data class PiperStorageUsage(
    val voices: Map<String, Long>, // voice id - bytes on disk
    val sharedBytes: Long,         // shared file espeak-ng-data
) {
    val totalBytes: Long
        get() = if (voices.isEmpty()) 0L else voices.values.sum() + sharedBytes
}