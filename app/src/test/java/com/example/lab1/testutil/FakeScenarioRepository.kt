package com.example.lab1.testutil

import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.domain.repository.ScenarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeScenarioRepository(initial: List<ScenarioRule> = emptyList()) : ScenarioRepository {
    private val list = MutableStateFlow(initial)
    private var nextId = 1L

    override val rules: Flow<List<ScenarioRule>> = list

    override suspend fun count(): Int = list.value.size

    override suspend fun add(rule: ScenarioRule): Long? {
        if (list.value.any { it.isSameAs(rule) }) return null
        val id = nextId++
        list.value = list.value + rule.copy(id = id)
        return id
    }

    override suspend fun setEnabled(id: Long, enabled: Boolean) {
        list.value = list.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
    }

    override suspend fun delete(id: Long) {
        list.value = list.value.filterNot { it.id == id }
    }
}
