package com.example.lab1.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.lab1.data.local.db.dao.ScenarioRuleDao
import com.example.lab1.data.local.db.dao.SensorRecordDao
import com.example.lab1.data.local.db.entity.ScenarioRuleEntity
import com.example.lab1.data.local.db.entity.SensorRecordEntity

/** Room database (an abstraction over SQLite). The single instance is provided by Hilt (DatabaseModule). */
@Database(
    entities = [SensorRecordEntity::class, ScenarioRuleEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sensorRecordDao(): SensorRecordDao

    abstract fun scenarioRuleDao(): ScenarioRuleDao

    companion object {
        const val NAME = "safebox.db"
    }
}
