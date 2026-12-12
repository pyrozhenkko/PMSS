package com.example.lab1.presentation.control

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.model.ActuatorState
import com.example.lab1.domain.model.CommandSource
import com.example.lab1.domain.model.LedStatus
import com.example.lab1.presentation.common.ScreenColumn
import com.example.lab1.presentation.control.components.ActuatorSwitchesCard
import com.example.lab1.presentation.control.components.DecisionCard
import com.example.lab1.presentation.control.components.VirtualLampCard
import com.example.lab1.presentation.theme.SafeBoxTheme

/**
 * "Control" tab (Manual Control): actuator switches, the virtual lamp
 * controlled by the cloud, and the explanation of the current DecisionEngine decision.
 * A pure function: State in, Action out.
 */
@Composable
fun ControlScreen(state: ControlState, onAction: (ControlAction) -> Unit, modifier: Modifier = Modifier) {
    ScreenColumn(modifier) {
        Text("Manual Control", style = MaterialTheme.typography.titleLarge)
        ActuatorSwitchesCard(state.armed, state.actuators, onAction)
        Button(onClick = { onAction(ControlAction.ResetAlarm) }, modifier = Modifier.fillMaxWidth()) {
            Text("Reset alarm (AUTO mode)")
        }
        VirtualLampCard(state.ledStatus, state.cloudControlAvailable)
        DecisionCard(state.source, state.reason, state.actuators)
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ControlScreenPreview() {
    SafeBoxTheme {
        ControlScreen(
            state = ControlState(
                ledStatus = LedStatus.RED,
                source = CommandSource.CLOUD,
                actuators = ActuatorState(alarmOn = true, hasVibrator = true)
            ),
            onAction = {}
        )
    }
}
