package com.example.lab1.testutil

import com.example.lab1.data.local.db.dao.SensorRecordDao
import com.example.lab1.data.local.db.entity.SensorRecordEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeSensorRecordDao : SensorRecordDao {
    val rows = MutableStateFlow<List<SensorRecordEntity>>(emptyList())
    private var nextId = 1L

    /** Exceptions the next INSERTs throw, one per call. */
    val insertFailures = ArrayDeque<Throwable>()
    var insertCalls = 0
        private set
    var trimCalls = 0
        private set

    override suspend fun insert(record: SensorRecordEntity) {
        insertCalls++
        insertFailures.removeFirstOrNull()?.let { throw it }
        rows.value = rows.value + record.copy(id = nextId++)
    }

    override fun observeLast(n: Int): Flow<List<SensorRecordEntity>> =
        rows.map { it.sortedByDescending(SensorRecordEntity::timestamp).take(n).sortedBy(SensorRecordEntity::timestamp) }

    override fun observeAlarms(n: Int): Flow<List<SensorRecordEntity>> =
        rows.map { list -> list.filter { it.actionTriggered }.sortedByDescending { it.timestamp }.take(n) }

    override fun observeCount(): Flow<Int> = rows.map { it.size }

    override fun observeRecent(n: Int): Flow<List<SensorRecordEntity>> =
        rows.map { it.sortedByDescending(SensorRecordEntity::timestamp).take(n) }

    override fun observeUnsyncedCount(): Flow<Int> = rows.map { list -> list.count { !it.synced } }

    override suspend fun unsynced(n: Int): List<SensorRecordEntity> =
        rows.value.filter { !it.synced }.sortedBy { it.timestamp }.take(n)

    override suspend fun countUnsynced(): Int = rows.value.count { !it.synced }

    override suspend fun markSynced(id: Long) {
        rows.value = rows.value.map { if (it.id == id) it.copy(synced = true) else it }
    }

    override suspend fun deleteOlderThan(before: Long): Int {
        val old = rows.value.filter { it.timestamp < before && it.synced }
        rows.value = rows.value - old.toSet()
        return old.size
    }

    override suspend fun deleteOldestSynced(n: Int): Int {
        trimCalls++
        val oldest = rows.value.filter { it.synced }.sortedBy { it.timestamp }.take(n)
        rows.value = rows.value - oldest.toSet()
        return oldest.size
    }
}
