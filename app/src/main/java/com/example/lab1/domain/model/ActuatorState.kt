package com.example.lab1.domain.model

/** Actual state of the actuators - this is what the UI shows. */
data class ActuatorState(
    val alarmOn: Boolean = false,
    val flashlightOn: Boolean = false,
    val hasVibrator: Boolean = false,
    val hasFlash: Boolean = false,      // false - "virtual floodlight" (typical for the emulator)
    val pulseOn: Boolean = false        // the soft vibration of a user scenario
)
