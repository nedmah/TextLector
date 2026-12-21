package com.nedmah.textlector.common.platform.review

import android.content.Context
import com.nedmah.textlector.common.platform.activity.CurrentActivityHolder
import com.nedmah.textlector.common.platform.logging.CrashReporter
import kotlinx.coroutines.CancellationException
import ru.rustore.sdk.review.RuStoreReviewManagerFactory

class StoreReviewRequester(
    context: Context,
    private val activityHolder: CurrentActivityHolder,
) : ReviewRequester {

    private val manager = RuStoreReviewManagerFactory.create(context)

    override suspend fun requestReview() {
        if (activityHolder.resumedActivity == null) return reviewSkipped("app in background")

        try {
            val reviewInfo = manager.requestReviewFlow().awaitResult()
            if (activityHolder.resumedActivity == null) return reviewSkipped("app went to background")
            manager.launchReviewFlow(reviewInfo).awaitResult()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // RuStore not installed, user not signed in,
            // already reviewed, request limit reached, Never shown to the user
            CrashReporter.log("RuStore review not shown: ${e::class.simpleName}", tag = "Review")
        }
    }

    private fun reviewSkipped(reason: String) {
        CrashReporter.log("RuStore review not shown: $reason", tag = "Review")
    }
}