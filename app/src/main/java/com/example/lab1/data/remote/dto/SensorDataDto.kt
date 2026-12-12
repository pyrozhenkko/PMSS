package com.example.lab1.data.remote.dto

import com.example.lab1.data.remote.CloudSchema

/**
 * One sensor reading as it looks in the cloud JSON.
 * Gson needs the default values for deserialization; the class is kept by R8 (see rules.keep).
 */
data class SensorDataDto(
    val deviceId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val value: Float = 0f,
    val type: String = CloudSchema.SENSOR_TYPE_LIGHT,
    val state: String = "CLOSED"       // CLOSED | OPEN - safe state at the time of measurement
)
