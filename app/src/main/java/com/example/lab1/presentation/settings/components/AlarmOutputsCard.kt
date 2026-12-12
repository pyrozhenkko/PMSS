package com.example.lab1.presentation.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.settings.GuardOption
import com.example.lab1.presentation.settings.SettingsAction
import com.example.lab1.presentation.theme.SafeBoxTheme

/** What the alarm switches on. The switches apply at once, they need no Apply. */
@Composable
fun AlarmOutputsCard(settings: GuardSettings, onAction: (SettingsAction) -> Unit, modifier: Modifier = Modifier) {
    InfoCard(title = "Alarm outputs", modifier = modifier) {
        GuardOption.entries.forEach { option ->
            SettingSwitchRow(
                title = option.title,
                hint = option.hint,
                checked = when (option) {
                    GuardOption.AI_ALARM -> settings.aiAlarm
                    GuardOption.SIREN -> settings.siren
                    GuardOption.FLASHLIGHT -> settings.flashlight
                    GuardOption.BLE_ALARM -> settings.bleAlarm
                },
                onCheckedChange = { onAction(SettingsAction.SetOption(option, it)) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlarmOutputsCardPreview() {
    SafeBoxTheme { AlarmOutputsCard(GuardSettings(siren = false), onAction = {}) }
}
