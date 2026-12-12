package com.example.lab1.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Table name shared by the entity, the DAO queries and the migration. */
const val SCENARIO_RULES_TABLE = "scenario_rules"

/** A user smart scenario row. The enums are stored as their names (TEXT), so the table stays readable. */
@Entity(tableName = SCENARIO_RULES_TABLE)
data class ScenarioRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val condition: String,
    val threshold: Float,
    val aiClass: String,
    val action: String,
    val enabled: Boolean
)
