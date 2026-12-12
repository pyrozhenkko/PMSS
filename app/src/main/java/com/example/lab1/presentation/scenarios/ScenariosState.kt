package com.example.lab1.presentation.scenarios

import com.example.lab1.domain.model.ScenarioRule

/** State - everything the "Scenarios" screen shows. */
data class ScenariosState(
    val rules: List<ScenarioRule> = emptyList(),
    val activeRuleIds: Set<Long> = emptySet(),      // the rules whose condition holds right now
    val hubConnected: Boolean = false,              // a BLE_ALARM rule reaches only a connected hub
    val draft: ScenarioDraft = ScenarioDraft()
)
