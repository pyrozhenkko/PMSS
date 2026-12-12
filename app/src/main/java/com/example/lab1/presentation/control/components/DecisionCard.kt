package com.example.lab1.presentation.control.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.model.ActuatorState
import com.example.lab1.domain.model.CommandSource
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.theme.SafeBoxTheme

/** Why the actuators are in their current state: who commands them and what the decision logic says. */
@Composable
fun DecisionCard(source: CommandSource, reason: String, actuators: ActuatorState, modifier: Modifier = Modifier) {
    InfoCard(title = "Decision", modifier = modifier) {
        Text("Command source: $source", fontWeight = FontWeight.Bold)
        Text("Decision: $reason")
        Text("Siren: ${onOff(actuators.alarmOn)} - Floodlight: ${onOff(actuators.flashlightOn)}")
    }
}

private fun onOff(value: Boolean) = if (value) "ON" else "OFF"

@Preview(showBackground = true)
@Composable
private fun DecisionCardPreview() {
    SafeBoxTheme {
        DecisionCard(CommandSource.AUTO, "lux > 15 and guard armed - alarm", ActuatorState(alarmOn = true))
    }
}
