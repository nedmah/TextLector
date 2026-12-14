package com.nedmah.textlector.common.platform.review

import kotlinx.coroutines.suspendCancellableCoroutine
import ru.rustore.sdk.core.tasks.Task
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// sdk's Task.await() blocks the calling thread on a latch
internal suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result -> if (cont.isActive) cont.resume(result) }
    addOnFailureListener { error -> if (cont.isActive) cont.resumeWithException(error) }
}