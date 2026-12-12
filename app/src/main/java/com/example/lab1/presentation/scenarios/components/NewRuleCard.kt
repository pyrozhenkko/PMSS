package com.example.lab1.presentation.scenarios.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.presentation.common.ChipRow
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.common.NumberField
import com.example.lab1.presentation.scenarios.ScenarioDraft
import com.example.lab1.presentation.scenarios.ScenariosAction
import com.example.lab1.presentation.theme.SafeBoxTheme

/** The form of a new rule: IF <condition> THEN <action>. */
@Composable
fun NewRuleCard(draft: ScenarioDraft, onAction: (ScenariosAction) -> Unit, modifier: Modifier = Modifier) {
    InfoCard(title = "New rule", modifier = modifier) {
        Text("IF", fontWeight = FontWeight.Bold)
        ChipRow(ScenarioCondition.entries, draft.condition, { it.title }, { onAction(ScenariosAction.SetCondition(it)) })
        if (draft.condition == ScenarioCondition.AI_CLASS) {
            ChipRow(AccessClass.entries, draft.aiClass, { it.name }, { onAction(ScenariosAction.SetAiClass(it)) })
        } else {
            NumberField(
                value = draft.thresholdText,
                onValueChange = { onAction(ScenariosAction.SetThreshold(it)) },
                label = "Threshold",
                unit = "lux",
                error = draft.thresholdError
            )
        }
        Text("THEN", fontWeight = FontWeight.Bold)
        ChipRow(ScenarioAction.entries, draft.action, { it.title }, { onAction(ScenariosAction.SetAction(it)) })
        Button(
            onClick = { onAction(ScenariosAction.AddRule) },
            enabled = draft.isValid,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Add rule") }
    }
}

@Preview(showBackground = true)
@Composable
private fun NewRuleCardPreview() {
    SafeBoxTheme { NewRuleCard(ScenarioDraft(), onAction = {}) }
}

@Preview(showBackground = true)
@Composable
private fun NewRuleCardInvalidPreview() {
    SafeBoxTheme { NewRuleCard(ScenarioDraft(thresholdText = "99999"), onAction = {}) }
}
