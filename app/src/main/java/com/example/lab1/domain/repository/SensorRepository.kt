package com.example.lab1.domain.repository

import com.example.lab1.domain.model.SensorReading
import com.example.lab1.domain.model.SensorRecord
import kotlinx.coroutines.flow.Flow

/** The history of readings: Room first, then the cloud. */
interface SensorRepository {
    val chartRecords: Flow<List<SensorRecord>>
    val alarmRecords: Flow<List<SensorRecord>>
    val recordCount: Flow<Int>
    val recentRecords: Flow<List<SensorRecord>>
    val pendingRecords: Flow<Int>

    /** Locally first, then to the cloud. Without the network the row stays with synced = false. */
    suspend fun save(reading: SensorReading): Result<Unit>

    /** Sends everything that has not reached the cloud yet. */
    suspend fun syncPending(): Result<Unit>

    suspend fun pendingCount(): Int

    /** Deletes records older than the retention period. */
    suspend fun cleanup()
}
