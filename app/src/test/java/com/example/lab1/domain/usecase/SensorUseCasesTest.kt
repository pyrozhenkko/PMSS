package com.example.lab1.domain.usecase

import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.SensorReading
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.domain.usecase.sensor.CleanupOldRecordsUseCase
import com.example.lab1.domain.usecase.sensor.GetPendingCountUseCase
import com.example.lab1.domain.usecase.sensor.ObserveAnalyticsUseCase
import com.example.lab1.domain.usecase.sensor.ObserveDashboardUseCase
import com.example.lab1.domain.usecase.sensor.SaveSensorReadingUseCase
import com.example.lab1.domain.usecase.sensor.SyncPendingRecordsUseCase
import com.example.lab1.testutil.FakeActuator
import com.example.lab1.testutil.FakeBleConnector
import com.example.lab1.testutil.FakeSensorRepository
import com.example.lab1.testutil.FakeSettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SensorUseCasesTest {

    private val repository = FakeSensorRepository()
    private val record = SensorRecord(1, 1000L, 20f, actionTriggered = true, state = SafeState.OPEN)

    @Test
    fun save_passesTheReadingAndReturnsTheRepositoryResult() = runTest {
        val reading = SensorReading(30f, SafeState.OPEN, actionTriggered = true, timestamp = 5L)
        assertTrue(SaveSensorReadingUseCase(repository)(reading).isSuccess)
        assertEquals(listOf(reading), repository.saved)

        repository.saveResult = Result.failure(IOException("disk"))
        assertTrue(SaveSensorReadingUseCase(repository)(reading).isFailure)
    }

    @Test
    fun sync_cleanup_andPendingCount_delegateToTheRepository() = runTest {
        repository.pendingCountValue = 7
        assertTrue(SyncPendingRecordsUseCase(repository)().isSuccess)
        CleanupOldRecordsUseCase(repository)()
        assertEquals(7, GetPendingCountUseCase(repository)())
        assertEquals(1, repository.syncCalls)
        assertEquals(1, repository.cleanupCalls)
    }

    @Test
    fun dashboard_gathersAllModulesIntoOneSnapshot() = runTest {
        repository.recent.value = listOf(record)
        repository.pending.value = 3
        val ble = FakeBleConnector().apply { connection.value = ConnectionState.Connected }
        val snapshot = ObserveDashboardUseCase(repository, ble, FakeActuator())().first()
        assertEquals(listOf(record), snapshot.recentRecords)
        assertEquals(3, snapshot.pendingCount)
        assertEquals(ConnectionState.Connected, snapshot.bleConnection)
        assertTrue(snapshot.actuators.hasVibrator)
    }

    @Test
    fun analytics_carriesTheUserThresholdToTheChart() = runTest {
        repository.chart.value = listOf(record)
        repository.alarms.value = listOf(record)
        repository.count.value = 42
        val settings = FakeSettingsRepository(GuardSettings(openThreshold = 120f, closeThreshold = 80f))
        val snapshot = ObserveAnalyticsUseCase(repository, settings)().first()
        assertEquals(42, snapshot.totalRecords)
        assertEquals(120f, snapshot.openThreshold, 0f)
        assertEquals(listOf(record), snapshot.chartRecords)
        assertEquals(listOf(record), snapshot.alarmRecords)
    }
}
