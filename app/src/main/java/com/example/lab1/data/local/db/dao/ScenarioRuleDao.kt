package com.example.lab1.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.lab1.data.local.db.entity.SCENARIO_RULES_TABLE
import com.example.lab1.data.local.db.entity.ScenarioRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScenarioRuleDao {

    @Insert
    suspend fun insert(rule: ScenarioRuleEntity): Long

    /** Room re-emits the list after every change: a new rule applies at once. */
    @Query("SELECT * FROM $SCENARIO_RULES_TABLE ORDER BY id ASC")
    fun observeAll(): Flow<List<ScenarioRuleEntity>>

    @Query("SELECT * FROM $SCENARIO_RULES_TABLE")
    suspend fun getAll(): List<ScenarioRuleEntity>

    @Query("SELECT COUNT(*) FROM $SCENARIO_RULES_TABLE")
    suspend fun count(): Int

    @Query("UPDATE $SCENARIO_RULES_TABLE SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM $SCENARIO_RULES_TABLE WHERE id = :id")
    suspend fun delete(id: Long)
}
