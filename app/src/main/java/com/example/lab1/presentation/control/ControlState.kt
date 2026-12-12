package com.example.lab1.presentation.control

import com.example.lab1.domain.model.ActuatorState
import com.example.lab1.domain.model.CommandSource
import com.example.lab1.domain.model.DecisionReason
import com.example.lab1.domain.model.LedStatus

/** State - everything the "Control" screen shows. */
data class ControlState(
    val armed: Boolean = true,
    val ledStatus: LedStatus = LedStatus.OFF,
    val source: CommandSource = CommandSource.AUTO,
    val reason: String = DecisionReason.CLOSED,
    val cloudControlAvailable: Boolean = false,
    val actuators: ActuatorState = ActuatorState()      // the actual state of the siren and the flashlight
)
