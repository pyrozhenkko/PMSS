package com.example.lab1.domain.usecase.ai

import com.example.lab1.core.coroutines.DispatcherProvider
import com.example.lab1.domain.config.AiConfig
import com.example.lab1.domain.device.AccessClassifier
import com.example.lab1.domain.engine.LightWindowBuffer
import com.example.lab1.domain.model.AiObservation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * TYPE_LIGHT sends events only when the value changes, while the model needs evenly spaced samples.
 * So a timer puts the last value into the ring buffer every 100 ms (resampling), and every 500 ms
 * the filled window is passed to the model. A model failure ends the Flow with an exception.
 */
class ObserveAiPredictionsUseCase @Inject constructor(private val dispatchers: DispatcherProvider) {

    operator fun invoke(
        classifier: AccessClassifier,
        currentLux: () -> Float,
        isRunning: () -> Boolean
    ): Flow<AiObservation> = flow {
        val buffer = LightWindowBuffer()
        val samplesPerInference = (AiConfig.INFERENCE_PERIOD_MS / AiConfig.SAMPLE_PERIOD_MS).toInt()
        var samples = 0
        while (true) {
            delay(AiConfig.SAMPLE_PERIOD_MS)
            if (!isRunning()) continue
            buffer.add(currentLux())
            if (++samples % samplesPerInference != 0 || !buffer.isFull) continue
            emit(AiObservation(classifier.classify(buffer.toModelInput()), buffer.peak()))
        }
    }.flowOn(dispatchers.default)     // inference is CPU-intensive work, not for the main thread
}
