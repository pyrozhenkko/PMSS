package com.example.lab1.domain.usecase

import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.AiObservation
import com.example.lab1.domain.usecase.ai.ObserveAiPredictionsUseCase
import com.example.lab1.testutil.FakeClassifier
import com.example.lab1.testutil.TestDispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveAiPredictionsUseCaseTest {

    @Test
    fun noPredictionBeforeTheWindowIsFull_thenOneEveryHalfSecond() = runTest {
        val classifier = FakeClassifier()
        val observe = ObserveAiPredictionsUseCase(TestDispatchers(StandardTestDispatcher(testScheduler)))
        val results = mutableListOf<AiObservation>()
        backgroundScope.launch { observe(classifier, { 42f }, { true }).toList(results) }

        advanceTimeBy(1900)
        runCurrent()
        assertTrue(results.isEmpty())

        advanceTimeBy(2100 - 1900)            // 2.1 s: the 20th sample has been taken
        runCurrent()
        assertEquals(1, results.size)
        assertEquals(42f, results.single().peakLux, 0f)

        advanceTimeBy(1000)
        runCurrent()
        assertEquals(3, results.size)
    }

    @Test
    fun stoppedScreen_feedsNothingToTheModel() = runTest {
        val classifier = FakeClassifier()
        val observe = ObserveAiPredictionsUseCase(TestDispatchers(StandardTestDispatcher(testScheduler)))
        backgroundScope.launch { observe(classifier, { 42f }, { false }).toList() }
        advanceTimeBy(5000)
        runCurrent()
        assertEquals(0, classifier.classifyCalls)
    }

    @Test
    fun modelFailure_endsTheFlowWithTheException() = runTest {
        val classifier = FakeClassifier().apply { failWith = IllegalStateException("tflite crashed") }
        val observe = ObserveAiPredictionsUseCase(TestDispatchers(StandardTestDispatcher(testScheduler)))
        var caught: Throwable? = null
        backgroundScope.launch { observe(classifier, { 1f }, { true }).catch { caught = it }.toList() }
        advanceTimeBy(2100)
        runCurrent()
        assertEquals("tflite crashed", caught?.message)
    }

    @Test
    fun classifierPrediction_isPassedThrough() = runTest {
        val classifier = FakeClassifier(next = com.example.lab1.domain.model.Prediction(AccessClass.TAMPERING, 0.8f, listOf(0f, 0f, 0f, 1f)))
        val observe = ObserveAiPredictionsUseCase(TestDispatchers(StandardTestDispatcher(testScheduler)))
        val results = mutableListOf<AiObservation>()
        backgroundScope.launch { observe(classifier, { 5f }, { true }).toList(results) }
        advanceTimeBy(2100)
        runCurrent()
        assertEquals(AccessClass.TAMPERING, results.first().prediction.accessClass)
    }
}
