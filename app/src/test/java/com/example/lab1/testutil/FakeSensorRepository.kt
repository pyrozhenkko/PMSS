package com.example.lab1.testutil

import com.example.lab1.domain.model.SensorReading
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSensorRepository : SensorRepository {
    val chart = MutableStateFlow<List<SensorRecord>>(emptyList())
    val alarms = MutableStateFlow<List<SensorRecord>>(emptyList())
    val count = MutableStateFlow(0)
    val recent = MutableStateFlow<List<SensorRecord>>(emptyList())
    val pending = MutableStateFlow(0)

    override val chartRecords: Flow<List<SensorRecord>> = chart
    override val alarmRecords: Flow<List<SensorRecord>> = alarms
    override val recordCount: Flow<Int> = count
    override val recentRecords: Flow<List<SensorRecord>> = recent
    override val pendingRecords: Flow<Int> = pending

    val saved = mutableListOf<SensorReading>()
    var saveResult: Result<Unit> = Result.success(Unit)
    var syncResult: Result<Unit> = Result.success(Unit)
    var syncCalls = 0
        private set
    var cleanupCalls = 0
        private set
    var pendingCountValue = 0

    override suspend fun save(reading: SensorReading): Result<Unit> {
        saved += reading
        return saveResult
    }

    override suspend fun syncPending(): Result<Unit> {
        syncCalls++
        return syncResult
    }

    override suspend fun pendingCount(): Int = pendingCountValue

    override suspend fun cleanup() {
        cleanupCalls++
    }
}
