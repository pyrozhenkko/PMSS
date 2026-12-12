package com.example.lab1.core.util

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SuspendRunCatchingTest {

    @Test
    fun success_isWrapped() = runTest {
        assertEquals(5, suspendRunCatching { 5 }.getOrNull())
    }

    @Test
    fun exception_becomesFailure() = runTest {
        val result = suspendRunCatching { throw IOException("boom") }
        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun timeout_becomesFailureBecauseTheCoroutineIsAlive() = runTest {
        val result = suspendRunCatching { withTimeout(10) { delay(1000) } }
        assertTrue(result.isFailure)
    }

    @Test
    fun cancellationOfTheCoroutine_isNotSwallowed() = runTest {
        var reachedAfter = false
        val job = launch {
            suspendRunCatching { delay(10_000) }
            reachedAfter = true
        }
        testScheduler.runCurrent()
        job.cancel(CancellationException("stop"))
        job.join()
        assertTrue(!reachedAfter)
    }
}
