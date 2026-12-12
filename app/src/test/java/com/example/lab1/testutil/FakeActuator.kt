package com.example.lab1.testutil

import com.example.lab1.domain.device.ActuatorController
import com.example.lab1.domain.model.ActuatorState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Remembers what the guard asked the hardware to do. */
class FakeActuator : ActuatorController {
    private val _state = MutableStateFlow(ActuatorState(hasVibrator = true, hasFlash = true))
    override val state: StateFlow<ActuatorState> = _state

    var shutdownCalls = 0
        private set

    override fun triggerAlarm() {
        _state.value = _state.value.copy(alarmOn = true)
    }

    override fun stopAlarm() {
        _state.value = _state.value.copy(alarmOn = false)
    }

    override fun setPulseVibration(enabled: Boolean) {
        _state.value = _state.value.copy(pulseOn = enabled)
    }

    override fun toggleFlashlight(status: Boolean) {
        _state.value = _state.value.copy(flashlightOn = status)
    }

    override fun shutdown() {
        shutdownCalls++
        _state.value = ActuatorState(hasVibrator = true, hasFlash = true)
    }
}
