package com.example.lab1.presentation.monitor.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.model.ActuatorState
import com.example.lab1.domain.model.GuardState
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.monitor.MonitorAction
import com.example.lab1.presentation.theme.SafeBoxTheme
import com.example.lab1.presentation.theme.extraColors

/** The quick actuator buttons - the same commands as on the Control screen, one tap away. */
@Composable
fun QuickControlsCard(
    guard: GuardState,
    actuators: ActuatorState,
    onAction: (MonitorAction) -> Unit,
    modifier: Modifier = Modifier
) {
    InfoCard(title = "Quick control", modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Guard armed", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Switch(checked = guard.armed, onCheckedChange = { onAction(MonitorAction.SetArmed(it)) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleButton("Siren", actuators.alarmOn, { onAction(MonitorAction.SetAlarm(it)) }, Modifier.weight(1f))
            ToggleButton("Light", actuators.flashlightOn, { onAction(MonitorAction.SetFlashlight(it)) }, Modifier.weight(1f))
            OutlinedButton(onClick = { onAction(MonitorAction.ResetAlarm) }, modifier = Modifier.weight(1f)) {
                Text("Reset")
            }
        }
        val vibrating = actuators.pulseOn || actuators.alarmOn
        Text(
            text = "Source: ${guard.source} - vibration: ${if (vibrating) "ON" else "OFF"}",
            style = MaterialTheme.typography.bodySmall
        )
        guard.activeScenarios.forEach { rule ->
            Text(
                text = "> ${rule.describe()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.extraColors.warning
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuickControlsCardPreview() {
    SafeBoxTheme {
        QuickControlsCard(
            guard = GuardState(alarm = true),
            actuators = ActuatorState(alarmOn = true, hasVibrator = true),
            onAction = {}
        )
    }
}
