package com.nedmah.textlector.common.platform.review

import android.content.Context
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.android.play.core.review.ReviewManagerFactory
import com.nedmah.textlector.common.platform.activity.CurrentActivityHolder
import com.nedmah.textlector.common.platform.logging.CrashReporter
import kotlin.coroutines.cancellation.CancellationException

class StoreReviewRequester(
    context: Context,
    private val activityHolder: CurrentActivityHolder,
) : ReviewRequester {

    private val manager = ReviewManagerFactory.create(context)

    override suspend fun requestReview() {
        if (activityHolder.resumedActivity == null) return reviewSkipped("app in background")
        try {
            val reviewInfo = manager.requestReview()
            val activity = activityHolder.resumedActivity ?: return reviewSkipped("app went to background")
            manager.launchReview(activity, reviewInfo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reviewSkipped(e::class.simpleName.orEmpty())
        }
    }

    private fun reviewSkipped(reason: String) {
        CrashReporter.log("Play review not shown: $reason", tag = "Review")
    }
}