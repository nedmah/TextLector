package com.nedmah.textlector.common.platform.share

/** When another app handed smth via "Share" or "Open with" */
sealed interface SharedContent {
    data class Link(val url: String) : SharedContent
    data class Text(val text: String) : SharedContent
    data class File(val uri: String, val mimeType: String, val fileName: String?) : SharedContent

    companion object {
        private val UrlPattern = Regex("""https?://\S+""")
        private const val UrlTrailingPunctuation = ".,;:!?)]}\"'»"

        private const val MaxTextAroundLink = 200

        fun fromSharedText(text: String): SharedContent? {
            val trimmed = text.trim()
            if (trimmed.isEmpty()) return null
            val url = UrlPattern.find(trimmed)?.value?.trimEnd { it in UrlTrailingPunctuation }
                ?: return Text(trimmed)
            val around = trimmed.replace(url, "").trim()
            return if (around.length <= MaxTextAroundLink) Link(url) else Text(trimmed)
        }
    }
}