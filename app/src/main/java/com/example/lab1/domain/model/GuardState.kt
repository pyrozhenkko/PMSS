package com.example.lab1.domain.model

/** State of the safe protection shared by the Monitor, Control and BLE screens. */
data class GuardState(
    val safeState: SafeState = SafeState.CLOSED,
    val alarm: Boolean = false,
    val flashlight: Boolean = false,
    val armed: Boolean = true,
    val ledStatus: LedStatus = LedStatus.OFF,
    val source: CommandSource = CommandSource.AUTO,
    val reason: String = DecisionReason.CLOSED,
    val activeScenarios: List<ScenarioRule> = emptyList(),     // the user rules that hold now
    val hubAlarm: Boolean = false                              // what the BLE hub has been told
)
