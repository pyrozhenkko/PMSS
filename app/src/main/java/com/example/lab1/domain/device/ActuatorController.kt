package com.example.lab1.domain.device

import com.example.lab1.domain.model.ActuatorState
import kotlinx.coroutines.flow.StateFlow

/** The siren (vibration + tone), the soft scenario vibration and the flashlight of the phone. */
interface ActuatorController {
    val state: StateFlow<ActuatorState>

    fun triggerAlarm()

    fun stopAlarm()

    fun setPulseVibration(enabled: Boolean)

    fun toggleFlashlight(status: Boolean)

    /** No actuator is left switched on. */
    fun shutdown()
}
