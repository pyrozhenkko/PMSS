package com.example.lab1.presentation.scenarios

import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition

/** Action - what the user can do on this screen. */
sealed interface ScenariosAction {
    data class SetCondition(val condition: ScenarioCondition) : ScenariosAction
    data class SetThreshold(val text: String) : ScenariosAction
    data class SetAiClass(val aiClass: AccessClass) : ScenariosAction
    data class SetAction(val action: ScenarioAction) : ScenariosAction
    data object AddRule : ScenariosAction
    data class SetEnabled(val id: Long, val enabled: Boolean) : ScenariosAction
    data class DeleteRule(val id: Long) : ScenariosAction
}
