package com.example.lab1.presentation.control

import com.example.lab1.domain.guard.SafeGuard
import com.example.lab1.domain.model.ActuatorState
import com.example.lab1.domain.model.GuardState
import com.example.lab1.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** The "Control" screen (Manual Control): manual switches over the shared safe protection. */
@HiltViewModel
class ControlViewModel @Inject constructor(
    private val guard: SafeGuard
) : MviViewModel<ControlState, ControlAction>(
    toState(guard.state.value, guard.actuators.value, guard.isCloudControlAvailable)
) {

    init {
        // The decision and the actuators can also be changed by the sensor or the cloud, not only by this screen
        launchSafely {
            combine(guard.state, guard.actuators) { guardState, actuators ->
                toState(guardState, actuators, guard.isCloudControlAvailable)
            }.collect { newState -> setState { newState } }
        }
    }

    override fun onAction(action: ControlAction) {
        when (action) {
            is ControlAction.SetArmed -> guard.setArmed(action.armed)
            is ControlAction.SetFlashlight -> guard.setManualFlashlight(action.enabled)
            is ControlAction.SetAlarm -> guard.setManualAlarm(action.enabled)
            ControlAction.ResetAlarm -> guard.resetAlarm()
        }
    }
}

private fun toState(guardState: GuardState, actuators: ActuatorState, cloudControlAvailable: Boolean) =
    ControlState(
        armed = guardState.armed,
        ledStatus = guardState.ledStatus,
        source = guardState.source,
        reason = guardState.reason,
        cloudControlAvailable = cloudControlAvailable,
        actuators = actuators
    )
