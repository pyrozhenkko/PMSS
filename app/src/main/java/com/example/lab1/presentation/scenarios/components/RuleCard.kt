package com.example.lab1.presentation.scenarios.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.presentation.scenarios.ScenariosAction
import com.example.lab1.presentation.theme.SafeBoxTheme

/** One saved rule: its text, its status (active / waiting / off), the switch and the delete button. */
@Composable
fun RuleCard(
    rule: ScenarioRule,
    isActive: Boolean,
    hubConnected: Boolean,
    onAction: (ScenariosAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val container = if (isActive) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = container)) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(rule.describe(), fontWeight = FontWeight.Bold)
                Text(
                    text = if (isActive) "ACTIVE now" else if (rule.enabled) "waiting" else "off",
                    style = MaterialTheme.typography.bodySmall
                )
                if (rule.action == ScenarioAction.BLE_ALARM && rule.enabled && !hubConnected) {
                    Text(
                        text = "BLE hub not connected - connect the lock on the BLE tab",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                TextButton(onClick = { onAction(ScenariosAction.DeleteRule(rule.id)) }) { Text("Delete") }
            }
            Switch(checked = rule.enabled, onCheckedChange = { onAction(ScenariosAction.SetEnabled(rule.id, it)) })
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RuleCardActivePreview() {
    SafeBoxTheme {
        RuleCard(
            rule = ScenarioRule(1, ScenarioCondition.LUX_ABOVE, 10f, action = ScenarioAction.VIBRATION),
            isActive = true,
            hubConnected = false,
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RuleCardNoHubPreview() {
    SafeBoxTheme {
        RuleCard(
            rule = ScenarioRule(2, ScenarioCondition.AI_CLASS, action = ScenarioAction.BLE_ALARM),
            isActive = false,
            hubConnected = false,
            onAction = {}
        )
    }
}
