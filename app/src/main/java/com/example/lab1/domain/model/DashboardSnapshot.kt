package com.example.lab1.domain.model

/** What the dashboard gathers from the other modules. */
data class DashboardSnapshot(
    val recentRecords: List<SensorRecord> = emptyList(),   // the last 5 DB rows
    val pendingCount: Int = 0,                             // rows waiting for the network
    val bleConnection: ConnectionState = ConnectionState.Idle,
    val actuators: ActuatorState = ActuatorState()         // the actual siren, flashlight and vibration
)
