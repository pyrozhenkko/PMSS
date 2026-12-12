package com.example.lab1.data.repository

import android.database.sqlite.SQLiteFullException
import com.example.lab1.data.local.db.entity.SensorRecordEntity
import com.example.lab1.data.remote.CloudConfig
import com.example.lab1.domain.config.RecordingConfig
import com.example.lab1.domain.error.DomainException
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.SensorReading
import com.example.lab1.testutil.FakeClock
import com.example.lab1.testutil.FakeCloudApi
import com.example.lab1.testutil.FakeDeviceIdProvider
import com.example.lab1.testutil.FakeNetworkMonitor
import com.example.lab1.testutil.FakeSensorRecordDao
import com.example.lab1.testutil.TestDispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SensorRepositoryImplTest {

    private val dao = FakeSensorRecordDao()
    private val api = FakeCloudApi()
    private val network = FakeNetworkMonitor(online = true)
    private val clock = FakeClock()
    private var config = CloudConfig("https://example.firebaseio.com/", null)

    private fun TestScope.repository() = SensorRepositoryImpl(
        dao, api, network, FakeDeviceIdProvider("dev-1"), config, clock, TestDispatchers(StandardTestDispatcher(testScheduler))
    )

    private val reading = SensorReading(25f, SafeState.OPEN, actionTriggered = true, timestamp = 1000L)

    @Test
    fun online_readingIsSavedAndSentToTheCloud() = runTest {
        val result = repository().save(reading)
        assertTrue(result.isSuccess)
        assertEquals(1, api.posted.size)
        assertEquals(1, api.latest.size)
        assertEquals("OPEN", api.posted.single().state)
        assertTrue(dao.rows.value.single().synced)
    }

    @Test
    fun offline_readingStaysInTheQueueAndTheResultExplainsWhy() = runTest {
        network.online.value = false
        val result = repository().save(reading)
        assertEquals("No Internet", (result.exceptionOrNull() as DomainException).message)
        assertEquals(1, repository().pendingCount())
        assertTrue(api.posted.isEmpty())
    }

    @Test
    fun cloudNotConfigured_readingIsStoredLocallyOnly() = runTest {
        config = CloudConfig("", null)
        val result = repository().save(reading)
        assertTrue(result.exceptionOrNull() is DomainException)
        assertEquals(1, dao.rows.value.size)
        assertEquals(false, dao.rows.value.single().synced)
    }

    @Test
    fun technicalFailure_keepsTheOriginalExceptionAndTheRecord() = runTest {
        api.failWith = IOException("connection reset")
        val result = repository().save(reading)
        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals(1, repository().pendingCount())
    }

    @Test
    fun hangingServer_endsWithATimeoutInsteadOfBlockingForever() = runTest {
        api.hang = true
        val result = repository().save(reading)
        assertTrue(result.isFailure)
        assertEquals(1, repository().pendingCount())
    }

    @Test
    fun afterTheNetworkIsBack_theQueueIsSentInOrder() = runTest {
        network.online.value = false
        val repository = repository()
        repository.save(reading.copy(timestamp = 3L))
        repository.save(reading.copy(timestamp = 1L))
        repository.save(reading.copy(timestamp = 2L))

        network.online.value = true
        assertTrue(repository.syncPending().isSuccess)

        assertEquals(listOf(1L, 2L, 3L), api.posted.map { it.timestamp })
        assertEquals(0, repository.pendingCount())
    }

    @Test
    fun longQueue_isSentInSeveralBatches() = runTest {
        dao.rows.value = (1..RecordingConfig.PENDING_QUEUE_MAX + 50).map {
            SensorRecordEntity(it.toLong(), it.toLong(), 1f, false, "CLOSED")
        }
        assertTrue(repository().syncPending().isSuccess)
        assertEquals(RecordingConfig.PENDING_QUEUE_MAX + 50, api.posted.size)
    }

    @Test
    fun fullStorage_oldestSyncedHistoryIsDeletedAndTheInsertIsRetried() = runTest {
        dao.rows.value = listOf(SensorRecordEntity(100, 1L, 1f, false, "CLOSED", synced = true))
        dao.insertFailures.add(SQLiteFullException("disk full"))
        val result = repository().save(reading)
        assertTrue(result.isSuccess)
        assertEquals(1, dao.trimCalls)
        assertTrue(dao.rows.value.none { it.id == 100L })
        assertEquals(1, dao.rows.value.size)
    }

    @Test
    fun fullStorageThatStaysFull_readingGoesStraightToTheCloud() = runTest {
        dao.insertFailures.add(SQLiteFullException("disk full"))
        dao.insertFailures.add(SQLiteFullException("disk full"))
        val result = repository().save(reading)
        assertTrue(result.isSuccess)
        assertEquals(1, api.posted.size)
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun fullStorageAndNoNetwork_theReadingIsReportedAsLost() = runTest {
        network.online.value = false
        dao.insertFailures.add(SQLiteFullException("disk full"))
        dao.insertFailures.add(SQLiteFullException("disk full"))
        val result = repository().save(reading)
        assertTrue((result.exceptionOrNull() as DomainException).message!!.contains("lost"))
    }

    @Test
    fun cleanup_removesOnlyOldSyncedRows() = runTest {
        clock.now = RecordingConfig.RETENTION_MS + 10_000L
        dao.rows.value = listOf(
            SensorRecordEntity(1, 1L, 1f, false, "CLOSED", synced = true),         // old and synced: deleted
            SensorRecordEntity(2, 2L, 1f, false, "CLOSED", synced = false),        // old but not in the cloud: kept
            SensorRecordEntity(3, clock.now, 1f, false, "CLOSED", synced = true)   // fresh: kept
        )
        repository().cleanup()
        assertEquals(listOf(2L, 3L), dao.rows.value.map { it.id })
    }

    @Test
    fun streams_mapRowsToDomainModels() = runTest {
        val repository = repository()
        dao.rows.value = listOf(
            SensorRecordEntity(1, 1L, 5f, true, "OPEN"),
            SensorRecordEntity(2, 2L, 6f, false, "UNKNOWN_STATE", synced = true)
        )
        assertEquals(2, repository.recordCount.first())
        assertEquals(1, repository.pendingRecords.first())
        assertEquals(listOf(SafeState.OPEN, SafeState.CLOSED), repository.chartRecords.first().map { it.state })
        assertEquals(1, repository.alarmRecords.first().size)
        assertEquals(2L, repository.recentRecords.first().first().id)
    }
}
