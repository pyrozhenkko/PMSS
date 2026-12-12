package com.example.lab1.testutil

import com.example.lab1.data.local.db.dao.ScenarioRuleDao
import com.example.lab1.data.local.db.entity.ScenarioRuleEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeScenarioRuleDao : ScenarioRuleDao {
    val rows = MutableStateFlow<List<ScenarioRuleEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(rule: ScenarioRuleEntity): Long {
        val id = nextId++
        rows.value = rows.value + rule.copy(id = id)
        return id
    }

    override fun observeAll(): Flow<List<ScenarioRuleEntity>> = rows

    override suspend fun getAll(): List<ScenarioRuleEntity> = rows.value

    override suspend fun count(): Int = rows.value.size

    override suspend fun setEnabled(id: Long, enabled: Boolean) {
        rows.value = rows.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
    }

    override suspend fun delete(id: Long) {
        rows.value = rows.value.filterNot { it.id == id }
    }
}
