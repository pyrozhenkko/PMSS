package com.example.lab1.domain.model

/** Result of the rules: the actions active now and the rules that have just fired. */
data class ScenarioResult(
    val actions: Set<ScenarioAction> = emptySet(),
    val activeRules: List<ScenarioRule> = emptyList(),
    val fired: List<ScenarioRule> = emptyList(),
    val isPending: Boolean = false      // a condition holds, but its confirmation time has not passed yet
)
