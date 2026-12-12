package com.example.lab1.presentation.scenarios

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.config.ScenarioConfig
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.presentation.common.ScreenColumn
import com.example.lab1.presentation.scenarios.components.NewRuleCard
import com.example.lab1.presentation.scenarios.components.RuleCard
import com.example.lab1.presentation.theme.SafeBoxTheme

/**
 * "Scenarios" tab - the user smart rules "IF the light level > X THEN switch the vibration on".
 * A pure function: State in, Action out.
 */
@Composable
fun ScenariosScreen(state: ScenariosState, onAction: (ScenariosAction) -> Unit, modifier: Modifier = Modifier) {
    ScreenColumn(modifier) {
        Text("Smart scenarios", style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Rules are kept in Room and work without the Internet. Noise filter: a lux rule fires after " +
                "${ScenarioConfig.CONFIRM_MS} ms and is released ${ScenarioConfig.HYSTERESIS_LUX.toInt()} lux " +
                "past its threshold.",
            style = MaterialTheme.typography.bodySmall
        )
        NewRuleCard(state.draft, onAction)
        Text("Rules (${state.rules.size} of ${ScenarioConfig.MAX_RULES})", style = MaterialTheme.typography.titleMedium)
        if (state.rules.isEmpty()) {
            Text("No rules yet - add the first one above.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        state.rules.forEach { rule ->
            RuleCard(rule, isActive = rule.id in state.activeRuleIds, hubConnected = state.hubConnected, onAction)
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ScenariosScreenPreview() {
    val rules = listOf(
        ScenarioRule(
            id = 1, condition = ScenarioCondition.LUX_ABOVE, threshold = 10f, action = ScenarioAction.VIBRATION
        ),
        ScenarioRule(id = 2, condition = ScenarioCondition.AI_CLASS, action = ScenarioAction.BLE_ALARM, enabled = false)
    )
    SafeBoxTheme {
        ScenariosScreen(ScenariosState(rules = rules, activeRuleIds = setOf(1L)), onAction = {})
    }
}
