package com.example.lab1.testutil

import com.example.lab1.domain.device.AccessClassifier
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.Prediction

class FakeClassifier(
    override val isAvailable: Boolean = true,
    var next: Prediction = Prediction(AccessClass.CLOSED, 0.99f, listOf(0.99f, 0f, 0f, 0f))
) : AccessClassifier {
    var failWith: RuntimeException? = null
    var classifyCalls = 0
        private set
    var closed = false
        private set

    override fun classify(window: FloatArray): Prediction {
        classifyCalls++
        failWith?.let { throw it }
        return next
    }

    override fun close() {
        closed = true
    }
}
