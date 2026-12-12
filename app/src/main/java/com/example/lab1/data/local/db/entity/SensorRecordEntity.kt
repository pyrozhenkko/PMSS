package com.example.lab1.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Table name shared by the entity, the DAO queries and the migrations. */
const val SENSOR_RECORDS_TABLE = "sensor_records"

/**
 * A row of the sensor_records table: one reading of the light sensor.
 * The index on timestamp speeds up the "last N records" query for the chart.
 */
@Entity(tableName = SENSOR_RECORDS_TABLE, indices = [Index("timestamp")])
data class SensorRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,                // measurement time, ms since 1970
    val sensorValue: Float,             // illuminance, lux
    val actionTriggered: Boolean,       // true - the alarm (actuator) fired at this moment
    val state: String,                  // safe state name at the time of measurement
    val synced: Boolean = false         // false - not in the cloud yet, sent when the network is back
)
