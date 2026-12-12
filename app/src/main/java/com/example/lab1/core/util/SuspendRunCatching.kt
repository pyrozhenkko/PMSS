package com.example.lab1.core.util

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/**
 * runCatching that does not swallow the cancellation of the coroutine itself: if the coroutine was cancelled,
 * the exception goes on. A timeout (withTimeout) leaves the coroutine alive, so it becomes a normal failure.
 */
suspend inline fun <T> suspendRunCatching(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: Throwable) {
    currentCoroutineContext().ensureActive()
    Result.failure(e)
}
