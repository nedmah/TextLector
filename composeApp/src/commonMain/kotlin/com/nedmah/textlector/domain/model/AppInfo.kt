package com.nedmah.textlector.domain.model

data class AppInfo(
    val versionName: String,
    val buildNumber: String,
    val device: String,          // shown in the feedback email subject
    val rateTarget: RateTarget?, // null: no rate row on this platform yet
)

sealed interface RateTarget {
    data class Store(val url: String) : RateTarget
    data object GitHubStar : RateTarget
}

object AppLinks {
    const val GITHUB = "https://github.com/nedmah/TextLector"
    const val PRIVACY_POLICY = "https://github.com/nedmah/TextLector/blob/main/PRIVACY.md"
    const val FEEDBACK_EMAIL = "9hamden@gmail.com"
}