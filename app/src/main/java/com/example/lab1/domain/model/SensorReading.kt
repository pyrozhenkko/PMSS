package com.example.lab1.domain.model

/** One light reading as the use cases see it; the repository turns it into a Room row and JSON. */
data class SensorReading(
    val lux: Float,
    val safeState: SafeState,
    val actionTriggered: Boolean,       // true - the alarm fired at this moment
    val timestamp: Long = System.currentTimeMillis()
)
