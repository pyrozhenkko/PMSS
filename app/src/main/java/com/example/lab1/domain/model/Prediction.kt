package com.example.lab1.domain.model

/** Classification result: the most probable class and the probabilities of all classes. */
data class Prediction(
    val accessClass: AccessClass,
    val confidence: Float,
    val probabilities: List<Float>
)
