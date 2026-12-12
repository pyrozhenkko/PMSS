package com.example.lab1.domain.model

/** A stored reading (a row of the local history). */
data class SensorRecord(
    val id: Long = 0,
    val timestamp: Long,                // measurement time, ms since 1970
    val sensorValue: Float,             // illuminance, lux
    val actionTriggered: Boolean,       // true - the alarm (actuator) fired at this moment
    val state: SafeState = SafeState.CLOSED,
    val synced: Boolean = false         // false - not in the cloud yet, sent when the network is back
)
