package com.example.lab1.domain.device

import com.example.lab1.domain.model.Prediction
import java.io.Closeable

/** The on-device model that tells an opening from a flash. */
interface AccessClassifier : Closeable {
    /** false - the model could not be loaded; the threshold logic works without it. */
    val isAvailable: Boolean

    /** [window] - normalized samples from LightWindowBuffer.toModelInput(). */
    fun classify(window: FloatArray): Prediction
}
