package com.example.lab1.domain.model

/** Decision result: the safe state and which actuators must be switched on. */
data class Decision(
    val state: SafeState = SafeState.CLOSED,
    val alarm: Boolean = false,
    val flashlight: Boolean = false,
    val reason: String = DecisionReason.CLOSED,
    val autoAlarm: Boolean = false      // what automation alone would do, ignoring the manual overrides
)
