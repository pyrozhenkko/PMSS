package com.example.lab1.domain.repository

import com.example.lab1.domain.model.ScenarioRule
import kotlinx.coroutines.flow.Flow

/** The user smart scenarios; they live in Room, so they survive a restart and work without the Internet. */
interface ScenarioRepository {
    val rules: Flow<List<ScenarioRule>>

    suspend fun count(): Int

    /** null - the same rule already exists, nothing is added. */
    suspend fun add(rule: ScenarioRule): Long?

    suspend fun setEnabled(id: Long, enabled: Boolean)

    suspend fun delete(id: Long)
}
