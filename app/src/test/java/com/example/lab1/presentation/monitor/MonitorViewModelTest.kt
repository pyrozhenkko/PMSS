package com.example.lab1.presentation.monitor

import com.example.lab1.core.coroutines.DispatcherProvider
import com.example.lab1.domain.error.DomainException
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.domain.model.Prediction
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.usecase.ai.AssessAiThreatUseCase
import com.example.lab1.domain.usecase.ai.ObserveAiPredictionsUseCase
import com.example.lab1.domain.usecase.sensor.CleanupOldRecordsUseCase
import com.example.lab1.domain.usecase.sensor.GetPendingCountUseCase
import com.example.lab1.domain.usecase.sensor.ObserveDashboardUseCase
import com.example.lab1.domain.usecase.sensor.SaveSensorReadingUseCase
import com.example.lab1.domain.usecase.sensor.SyncPendingRecordsUseCase
import com.example.lab1.presentation.mvi.UiEvent
import com.example.lab1.testutil.FakeBleConnector
import com.example.lab1.testutil.FakeClassifier
import com.example.lab1.testutil.FakeDeviceIdProvider
import com.example.lab1.testutil.FakeLightSensorSource
import com.example.lab1.testutil.FakeNetworkMonitor
import com.example.lab1.testutil.FakeSensorRepository
import com.example.lab1.testutil.MviTestBase
import com.example.lab1.testutil.TestDispatchers
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MonitorViewModelTest : MviTestBase() {

    private val sensor = FakeLightSensorSource()
    private val network = FakeNetworkMonitor(online = true)
    private val repository = FakeSensorRepository()
    private val classifier = FakeClassifier(isAvailable = false)
    private val ble = FakeBleConnector()

    private fun createViewModel(
        classifier: FakeClassifier = this.classifier,
        dispatchers: DispatcherProvider = TestDispatchers(mainRule.dispatcher)
    ) = MonitorViewModel(
        sensorSource = sensor,
        networkMonitor = network,
        guard = createGuard(),
        classifier = classifier,
        clock = clock,
        saveReading = SaveSensorReadingUseCase(repository),
        syncPending = SyncPendingRecordsUseCase(repository),
        cleanupOldRecords = CleanupOldRecordsUseCase(repository),
        getPendingCount = GetPendingCountUseCase(repository),
        observeDashboard = ObserveDashboardUseCase(repository, ble, actuator),
        observeAiPredictions = ObserveAiPredictionsUseCase(dispatchers),
        assessAiThreat = AssessAiThreatUseCase(),
        deviceIdProvider = FakeDeviceIdProvider("dev-9")
    ).track()

    @Test
    fun initialState_describesTheDevice() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        val state = viewModel.state.value
        assertEquals("dev-9", state.deviceId)
        assertTrue(state.sensorAvailable)
        assertFalse(state.isRunning)
        assertFalse(state.ai.available)
        assertEquals(1, repository.cleanupCalls)
    }

    @Test
    fun start_listensToTheSensor_andStopUnsubscribes() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(MonitorAction.Start)
        viewModel.onAction(MonitorAction.Start)       // a second Start changes nothing
        runCurrent()
        assertTrue(viewModel.state.value.isRunning)

        sensor.flow.emit(7f)
        runCurrent()
        assertEquals(7f, viewModel.state.value.lightLevel, 0f)
        assertEquals(1, repository.saved.size)       // the first value is recorded at once

        viewModel.onAction(MonitorAction.Stop)
        runCurrent()
        assertFalse(viewModel.state.value.isRunning)
    }

    @Test
    fun smallChange_isNotRecordedAtOnce_bigOneIs() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(MonitorAction.Start)
        runCurrent()
        sensor.flow.emit(5f)
        runCurrent()
        sensor.flow.emit(6f)         // less than the 2 lux delta
        runCurrent()
        assertEquals(1, repository.saved.size)
        sensor.flow.emit(9f)
        runCurrent()
        assertEquals(2, repository.saved.size)
    }

    @Test
    fun heartbeat_recordsUnderConstantLight() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(MonitorAction.Start)
        runCurrent()
        sensor.flow.emit(5f)
        runCurrent()
        clock.advance(5_000)
        advanceTimeBy(5_001)
        runCurrent()
        assertEquals(2, repository.saved.size)
    }

    @Test
    fun openingTheSafe_isRecordedAsAlarm() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(MonitorAction.Start)
        runCurrent()
        sensor.flow.emit(60f)
        runCurrent()
        clock.advance(500)
        advanceTimeBy(501)
        runCurrent()
        assertTrue(viewModel.state.value.isSafeBreached)
        assertTrue(repository.saved.any { it.actionTriggered && it.safeState == SafeState.OPEN })
    }

    @Test
    fun stoppedScreen_doesNotRecordGuardEvents() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(MonitorAction.SetAlarm(true))
        runCurrent()
        assertTrue(repository.saved.isEmpty())
    }

    @Test
    fun syncSuccess_showsSynced() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(MonitorAction.Start)
        runCurrent()
        sensor.flow.emit(5f)
        runCurrent()
        assertTrue(viewModel.state.value.syncStatus is SyncStatus.Synced)
    }

    @Test
    fun syncFailureWhileOnline_showsOneGenericErrorForTheWholePeriod() = vmTest {
        repository.saveResult = Result.failure(IOException("raw technical text"))
        repository.pendingCountValue = 3
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.onAction(MonitorAction.Start)
        runCurrent()
        sensor.flow.emit(5f)
        runCurrent()
        sensor.flow.emit(50f)
        runCurrent()

        val status = viewModel.state.value.syncStatus as SyncStatus.Error
        assertEquals(3, status.queued)
        assertEquals(1, events.filterIsInstance<UiEvent.Error>().size)
    }

    @Test
    fun businessSyncFailure_isShownAsItIs() = vmTest {
        repository.saveResult = Result.failure(DomainException("The cloud is not configured"))
        val viewModel = createViewModel()
        viewModel.onAction(MonitorAction.Start)
        runCurrent()
        sensor.flow.emit(5f)
        runCurrent()
        val status = viewModel.state.value.syncStatus as SyncStatus.Error
        assertEquals(com.example.lab1.presentation.mvi.UiText.Plain("The cloud is not configured"), status.reason)
    }

    @Test
    fun goingOffline_warnsOnce_andComingBackSendsTheQueue() = vmTest {
        repository.pendingCountValue = 2
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        runCurrent()

        network.online.value = false
        runCurrent()
        assertFalse(viewModel.state.value.isOnline)
        assertEquals(SyncStatus.Pending(2), viewModel.state.value.syncStatus)
        assertEquals(1, events.filterIsInstance<UiEvent.Message>().size)

        network.online.value = true
        runCurrent()
        assertTrue(viewModel.state.value.isOnline)
        assertEquals(1, repository.syncCalls)
    }

    @Test
    fun quickControls_goToTheSharedGuard() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(MonitorAction.SetFlashlight(true))
        viewModel.onAction(MonitorAction.SetArmed(false))
        runCurrent()
        assertTrue(actuator.state.value.flashlightOn)
        assertFalse(viewModel.state.value.guard.armed)
        viewModel.onAction(MonitorAction.SetAlarm(true))
        viewModel.onAction(MonitorAction.ResetAlarm)
        runCurrent()
        assertFalse(actuator.state.value.alarmOn)
    }

    @Test
    fun aiPrediction_reachesTheStateAndRaisesTheAlarmWhenConfident() = vmTest {
        val ai = FakeClassifier(next = Prediction(AccessClass.OPENED, 0.95f, listOf(0f, 0.95f, 0f, 0f)))
        val viewModel = createViewModel(ai)
        viewModel.onAction(MonitorAction.Start)
        runCurrent()
        sensor.flow.emit(60f)
        runCurrent()
        advanceTimeBy(2_600)
        runCurrent()
        assertTrue(viewModel.state.value.ai.available)
        assertEquals(AccessClass.OPENED, viewModel.state.value.ai.prediction?.accessClass)
        assertTrue(viewModel.state.value.guard.alarm)
        assertTrue(cloud.events.any { it.first.startsWith(com.example.lab1.domain.model.EventTypes.AI_PREFIX) })
        assertEquals(1_000L, viewModel.state.value.ai.recordIntervalMs)
    }

    @Test
    fun modelFailure_switchesTheAiOff_butDoesNotCrash() = vmTest {
        val ai = FakeClassifier().apply { failWith = IllegalStateException("tflite crashed") }
        val viewModel = createViewModel(ai)
        val events = collectEvents(viewModel)
        viewModel.onAction(MonitorAction.Start)
        runCurrent()
        advanceTimeBy(2_600)
        runCurrent()
        assertFalse(viewModel.state.value.ai.available)
        assertTrue(events.any { it is UiEvent.Error })
    }

    @Test
    fun dashboard_followsTheModules() = vmTest {
        val viewModel = createViewModel()
        ble.connection.value = ConnectionState.Connected
        repository.pending.value = 4
        runCurrent()
        assertEquals(4, viewModel.state.value.dashboard.pendingCount)
        assertEquals(ConnectionState.Connected, viewModel.state.value.dashboard.bleConnection)
    }
}
