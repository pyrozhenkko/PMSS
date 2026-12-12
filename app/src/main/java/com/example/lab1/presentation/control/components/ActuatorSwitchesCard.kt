package com.example.lab1.presentation.control.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.model.ActuatorState
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.control.ControlAction
import com.example.lab1.presentation.theme.SafeBoxTheme

/** The manual switches: the guard mode, the flashlight and the siren. */
@Composable
fun ActuatorSwitchesCard(
    armed: Boolean,
    actuators: ActuatorState,
    onAction: (ControlAction) -> Unit,
    modifier: Modifier = Modifier
) {
    InfoCard(title = "Switches", modifier = modifier) {
        ControlSwitch("Guard (Armed)", armed, onCheckedChange = { onAction(ControlAction.SetArmed(it)) })
        ControlSwitch(
            label = if (actuators.hasFlash) "Flashlight (floodlight)" else "Flashlight (virtual floodlight)",
            checked = actuators.flashlightOn,
            onCheckedChange = { onAction(ControlAction.SetFlashlight(it)) }
        )
        ControlSwitch(
            label = if (actuators.hasVibrator) "Siren / vibration" else "Siren (no vibration motor)",
            checked = actuators.alarmOn,
            onCheckedChange = { onAction(ControlAction.SetAlarm(it)) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ActuatorSwitchesCardPreview() {
    SafeBoxTheme {
        ActuatorSwitchesCard(armed = true, actuators = ActuatorState(alarmOn = true, hasVibrator = true), onAction = {})
    }
}
