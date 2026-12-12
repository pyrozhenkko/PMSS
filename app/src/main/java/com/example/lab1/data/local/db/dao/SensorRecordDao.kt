package com.example.lab1.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.lab1.data.local.db.entity.SENSOR_RECORDS_TABLE
import com.example.lab1.data.local.db.entity.SensorRecordEntity
import kotlinx.coroutines.flow.Flow

/** Room verifies the SQL queries at compile time, not at run time. */
@Dao
interface SensorRecordDao {

    @Insert
    suspend fun insert(record: SensorRecordEntity)

    /** The last N records in chronological order - for the chart. */
    @Query(
        "SELECT * FROM (SELECT * FROM $SENSOR_RECORDS_TABLE ORDER BY timestamp DESC LIMIT :n) " +
            "ORDER BY timestamp ASC"
    )
    fun observeLast(n: Int): Flow<List<SensorRecordEntity>>

    /** Alarm log: the newest on top. */
    @Query("SELECT * FROM $SENSOR_RECORDS_TABLE WHERE actionTriggered = 1 ORDER BY timestamp DESC LIMIT :n")
    fun observeAlarms(n: Int): Flow<List<SensorRecordEntity>>

    @Query("SELECT COUNT(*) FROM $SENSOR_RECORDS_TABLE")
    fun observeCount(): Flow<Int>

    /** The newest records on top - the dashboard shows the last 5. */
    @Query("SELECT * FROM $SENSOR_RECORDS_TABLE ORDER BY timestamp DESC LIMIT :n")
    fun observeRecent(n: Int): Flow<List<SensorRecordEntity>>

    /** The size of the offline queue, live - the dashboard sees it fill up and drain. */
    @Query("SELECT COUNT(*) FROM $SENSOR_RECORDS_TABLE WHERE synced = 0")
    fun observeUnsyncedCount(): Flow<Int>

    /** The offline queue: the oldest first, so the cloud receives the readings in their order. */
    @Query("SELECT * FROM $SENSOR_RECORDS_TABLE WHERE synced = 0 ORDER BY timestamp ASC LIMIT :n")
    suspend fun unsynced(n: Int): List<SensorRecordEntity>

    @Query("SELECT COUNT(*) FROM $SENSOR_RECORDS_TABLE WHERE synced = 0")
    suspend fun countUnsynced(): Int

    @Query("UPDATE $SENSOR_RECORDS_TABLE SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: Long)

    /** Only synced rows: a reading that has not reached the cloud yet is never lost by the cleanup. */
    @Query("DELETE FROM $SENSOR_RECORDS_TABLE WHERE timestamp < :before AND synced = 1")
    suspend fun deleteOlderThan(before: Long): Int

    /** Frees space when the disk is full - the oldest history that is already in the cloud goes first. */
    @Query(
        "DELETE FROM $SENSOR_RECORDS_TABLE WHERE id IN " +
            "(SELECT id FROM $SENSOR_RECORDS_TABLE WHERE synced = 1 ORDER BY timestamp ASC LIMIT :n)"
    )
    suspend fun deleteOldestSynced(n: Int): Int
}
