package com.example.lab1.data.mapper

import com.example.lab1.data.local.db.entity.ScenarioRuleEntity
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioRule

/** null - the row holds a value this version does not know (for example, after a downgrade): it is skipped. */
fun ScenarioRuleEntity.toDomainOrNull(): ScenarioRule? {
    val condition = ScenarioCondition.entries.firstOrNull { it.name == condition } ?: return null
    val action = ScenarioAction.entries.firstOrNull { it.name == action } ?: return null
    val aiClass = AccessClass.entries.firstOrNull { it.name == aiClass } ?: AccessClass.TAMPERING
    return ScenarioRule(id, condition, threshold, aiClass, action, enabled)
}

fun ScenarioRule.toEntity() = ScenarioRuleEntity(
    id = id,
    condition = condition.name,
    threshold = threshold,
    aiClass = aiClass.name,
    action = action.name,
    enabled = enabled
)
