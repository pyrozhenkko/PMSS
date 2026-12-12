package com.example.lab1.presentation.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.validation.GuardSettingsErrors
import com.example.lab1.presentation.common.ScreenColumn
import com.example.lab1.presentation.settings.components.AlarmOutputsCard
import com.example.lab1.presentation.settings.components.ThresholdsCard
import com.example.lab1.presentation.theme.SafeBoxTheme

/**
 * "Settings" tab: what the user may tune - the opening and closing thresholds, the debounce, the AI confidence
 * and what the alarm switches on. A pure function: State in, Action out.
 */
@Composable
fun SettingsScreen(state: SettingsState, onAction: (SettingsAction) -> Unit, modifier: Modifier = Modifier) {
    ScreenColumn(modifier) {
        Text("Guard settings", style = MaterialTheme.typography.titleLarge)
        Text(
            text = "The values are checked while you type: a number outside the allowed range cannot be applied.",
            style = MaterialTheme.typography.bodySmall
        )
        ThresholdsCard(state, onAction)
        AlarmOutputsCard(state.saved, onAction)
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun SettingsScreenPreview() {
    SafeBoxTheme { SettingsScreen(SettingsState(), onAction = {}) }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun SettingsScreenErrorPreview() {
    val settings = GuardSettings()
    SafeBoxTheme {
        SettingsScreen(
            SettingsState(
                saved = settings,
                form = SettingsForm("5000", "12", "50", "100"),
                errors = GuardSettingsErrors(
                    openThreshold = "Allowed range: 1 to 1000 lux",
                    confirmMs = "Allowed range: 100 to 10000 ms",
                    aiConfidencePercent = "Allowed range: 50 to 99 %"
                )
            ),
            onAction = {}
        )
    }
}
