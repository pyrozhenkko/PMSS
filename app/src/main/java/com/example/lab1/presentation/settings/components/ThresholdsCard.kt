package com.example.lab1.presentation.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.common.NumberField
import com.example.lab1.presentation.settings.SettingsAction
import com.example.lab1.presentation.settings.SettingsState
import com.example.lab1.presentation.theme.SafeBoxTheme

/** The numeric fields of the guard with their messages, and the Apply / Defaults buttons. */
@Composable
fun ThresholdsCard(state: SettingsState, onAction: (SettingsAction) -> Unit, modifier: Modifier = Modifier) {
    InfoCard(title = "Thresholds", modifier = modifier) {
        NumberField(
            value = state.form.openThreshold,
            onValueChange = { onAction(SettingsAction.SetOpenThreshold(it)) },
            label = "Safe opens above",
            unit = "lux",
            error = state.errors.openThreshold
        )
        NumberField(
            value = state.form.closeThreshold,
            onValueChange = { onAction(SettingsAction.SetCloseThreshold(it)) },
            label = "Safe closes below",
            unit = "lux",
            error = state.errors.closeThreshold
        )
        NumberField(
            value = state.form.confirmMs,
            onValueChange = { onAction(SettingsAction.SetConfirmMs(it)) },
            label = "Opening confirmation",
            unit = "ms",
            allowDecimal = false,
            error = state.errors.confirmMs
        )
        NumberField(
            value = state.form.aiConfidencePercent,
            onValueChange = { onAction(SettingsAction.SetAiConfidence(it)) },
            label = "Minimum AI confidence",
            unit = "%",
            allowDecimal = false,
            error = state.errors.aiConfidencePercent
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onAction(SettingsAction.Apply) },
                enabled = state.canApply,
                modifier = Modifier.weight(1f)
            ) { Text("Apply") }
            OutlinedButton(
                onClick = { onAction(SettingsAction.ResetToDefaults) },
                modifier = Modifier.weight(1f)
            ) { Text("Defaults") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ThresholdsCardPreview() {
    SafeBoxTheme { ThresholdsCard(SettingsState(), onAction = {}) }
}
