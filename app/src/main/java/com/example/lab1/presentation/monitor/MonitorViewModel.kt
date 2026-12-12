package com.example.lab1.presentation.monitor

import androidx.lifecycle.viewModelScope
import com.example.lab1.R
import com.example.lab1.core.logging.AppLog
import com.example.lab1.core.util.TimeFormatter
import com.example.lab1.domain.config.RecordingConfig
import com.example.lab1.domain.device.AccessClassifier
import com.example.lab1.domain.device.Clock
import com.example.lab1.domain.device.DeviceIdProvider
import com.example.lab1.domain.device.LightSensorSource
import com.example.lab1.domain.device.NetworkMonitor
import com.example.lab1.domain.guard.SafeGuard
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.AiObservation
import com.example.lab1.domain.model.EventTypes
import com.example.lab1.domain.model.GuardState
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.SensorReading
import com.example.lab1.domain.usecase.ai.AssessAiThreatUseCase
import com.example.lab1.domain.usecase.ai.ObserveAiPredictionsUseCase
import com.example.lab1.domain.usecase.sensor.CleanupOldRecordsUseCase
import com.example.lab1.domain.usecase.sensor.GetPendingCountUseCase
import com.example.lab1.domain.usecase.sensor.ObserveDashboardUseCase
import com.example.lab1.domain.usecase.sensor.SaveSensorReadingUseCase
import com.example.lab1.domain.usecase.sensor.SyncPendingRecordsUseCase
import com.example.lab1.presentation.mvi.MviViewModel
import com.example.lab1.presentation.mvi.UiText
import com.example.lab1.presentation.mvi.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

private const val TAG = "SafeBox/MonitorViewModel"

/**
 * The main screen (Dashboard): the light sensor, the safe state, saving the readings, the on-device AI,
 * and the state of the other modules (Room, cloud, BLE, actuators) in one place.
 * The sensor is listened to only between the Start and Stop actions (onResume / onPause).
 */
@HiltViewModel
class MonitorViewModel @Inject constructor(
    private val sensorSource: LightSensorSource,
    private val networkMonitor: NetworkMonitor,
    private val guard: SafeGuard,
    private val classifier: AccessClassifier,
    private val clock: Clock,
    private val saveReading: SaveSensorReadingUseCase,
    private val syncPending: SyncPendingRecordsUseCase,
    private val cleanupOldRecords: CleanupOldRecordsUseCase,
    private val getPendingCount: GetPendingCountUseCase,
    private val observeDashboard: ObserveDashboardUseCase,
    private val observeAiPredictions: ObserveAiPredictionsUseCase,
    private val assessAiThreat: AssessAiThreatUseCase,
    deviceIdProvider: DeviceIdProvider
) : MviViewModel<MonitorState, MonitorAction>(
    MonitorState(
        sensorAvailable = sensorSource.isAvailable,
        isOnline = networkMonitor.isOnline.value,
        deviceId = deviceIdProvider.deviceId,
        ai = AiState(available = classifier.isAvailable)
    )
) {

    private var sensorJob: Job? = null
    private var lastGuard: GuardState? = null
    private var offlineNotified = false
    private var syncErrorNotified = false

    // When a reading is saved (Room, then the cloud)
    private var recordIntervalMs = RecordingConfig.INTERVAL_MS
    private var lastRecordAt = 0L
    private var lastRecordedLux = Float.NaN
    private var lastRecordedState = SafeState.CLOSED

    // Classification of the light window by the TensorFlow Lite model
    private var lastAccessClass = AccessClass.CLOSED

    init {
        launchSafely { guard.state.collect(::onGuardChanged) }
        launchSafely { networkMonitor.isOnline.collect { onNetworkChanged(it) } }
        // Timer-based record (heartbeat), because TYPE_LIGHT is silent under constant light
        launchSafely {
            while (isActive) {
                delay(recordIntervalMs)
                val sinceLast = clock.elapsedRealtime() - lastRecordAt
                if (currentState.isRunning && sinceLast >= recordIntervalMs) {
                    record(currentState.lightLevel, actionTriggered = false)
                }
            }
        }
        launchSafely { cleanupOldRecords() }
        startInference()
        // The dashboard gathers the live state of all modules into one State
        launchSafely { observeDashboard().collect { dashboard -> setState { copy(dashboard = dashboard) } } }
    }

    // The ONLY entry into the ViewModel - all actions come here
    override fun onAction(action: MonitorAction) {
        when (action) {
            MonitorAction.Start -> startSensor()
            MonitorAction.Stop -> stopSensor()
            // The quick buttons go to the same shared guard as the Control screen
            is MonitorAction.SetArmed -> guard.setArmed(action.armed)
            is MonitorAction.SetAlarm -> guard.setManualAlarm(action.enabled)
            is MonitorAction.SetFlashlight -> guard.setManualFlashlight(action.enabled)
            MonitorAction.ResetAlarm -> guard.resetAlarm()
        }
    }

    // ---------- Sensor ----------

    private fun startSensor() {
        if (sensorJob != null) return
        setState { copy(isRunning = true) }
        sensorJob = launchSafely {
            sensorSource.readings().collect(::onLightChanged)
        }
    }

    private fun stopSensor() {
        sensorJob?.cancel()     // cancelling the Flow -> unregisterListener()
        sensorJob = null
        setState { copy(isRunning = false) }
    }

    private fun onLightChanged(lux: Float) {
        setState { copy(lightLevel = lux) }
        guard.onLight(lux)
        // A significant change is recorded at once, without waiting for the timer
        if (lastRecordedLux.isNaN() || abs(lux - lastRecordedLux) >= RecordingConfig.DELTA_LUX) {
            record(lux, actionTriggered = false)
        }
    }

    /** Reaction to the decisions of the protection: the security events go to the DB and to the screen. */
    private fun onGuardChanged(guardState: GuardState) {
        val previous = lastGuard
        lastGuard = guardState
        setState { copy(isSafeBreached = guardState.safeState == SafeState.OPEN, guard = guardState) }
        if (previous == null) return        // the first value is the current state, not an event
        // The guard is shared: a stopped (hidden) screen does not log, otherwise the events would be doubled
        if (!currentState.isRunning) return

        val lux = currentState.lightLevel
        val opened = guardState.safeState == SafeState.OPEN && previous.safeState != SafeState.OPEN
        if (opened) {
            val time = TimeFormatter.time(clock.currentTimeMillis())
            AppLog.w(TAG, "UNAUTHORIZED ACCESS ATTEMPT at $time! Light level: $lux lux")
        }
        // A fired user scenario switches an actuator on too, so it is a security event
        val fired = guardState.activeScenarios.filter { it !in previous.activeScenarios }
        if (fired.isNotEmpty()) {
            showMessage(UiText.Plain(fired.joinToString(prefix = "Scenario: ") { it.describe() }))
        }
        // A security event does not wait for the timer (unless the lux record has already saved the new state)
        when {
            (guardState.alarm && !previous.alarm) || fired.isNotEmpty() -> record(lux, actionTriggered = true)
            guardState.safeState != lastRecordedState -> record(lux, actionTriggered = false)
        }
    }

    // ---------- Local database and cloud ----------

    private fun record(lux: Float, actionTriggered: Boolean) {
        lastRecordAt = clock.elapsedRealtime()
        lastRecordedLux = lux
        val reading = SensorReading(lux, guard.state.value.safeState, actionTriggered, clock.currentTimeMillis())
        lastRecordedState = reading.safeState
        sync { saveReading(reading) }
    }

    /** The repository decides where the data goes; here its result only becomes State and Event. */
    private fun sync(upload: suspend () -> Result<Unit>) = launchSafely {
        setState { copy(syncStatus = SyncStatus.Syncing) }
        upload()
            .onSuccess {
                syncErrorNotified = false
                setState { copy(syncStatus = SyncStatus.Synced(clock.currentTimeMillis())) }
            }
            .onFailure { onSyncFailed(it) }
    }

    private suspend fun onSyncFailed(error: Throwable) {
        val queued = getPendingCount()
        if (currentState.isOnline) {
            setState { copy(syncStatus = SyncStatus.Error(error.toUiText(), queued)) }
            // One message per failure period, not one per failed record (the stack trace is already in Logcat)
            if (!syncErrorNotified) {
                syncErrorNotified = true
                showError(error)
            }
        } else {
            setState { copy(syncStatus = SyncStatus.Pending(queued)) }
            notifyOffline()
        }
    }

    /** Offline - a warning; online - everything that has accumulated goes to the cloud. */
    private suspend fun onNetworkChanged(online: Boolean) {
        val changed = online != currentState.isOnline
        setState { copy(isOnline = online) }
        if (!changed) return
        val queued = getPendingCount()
        if (online) {
            offlineNotified = false
            if (queued > 0) sync { syncPending() }
        } else {
            if (queued > 0) setState { copy(syncStatus = SyncStatus.Pending(queued)) }
            notifyOffline()
        }
    }

    /** One message per offline period, not one per failed record. */
    private fun notifyOffline() {
        if (offlineNotified) return
        offlineNotified = true
        showMessage(UiText.of(R.string.msg_offline_queued))
    }

    // ---------- On-device AI ----------

    private fun startInference() {
        if (!classifier.isAvailable) return
        viewModelScope.launch {
            observeAiPredictions(classifier, { currentState.lightLevel }, { currentState.isRunning })
                .catch { error ->
                    // A model failure must not crash the app: without it the threshold logic works
                    setState { copy(ai = ai.copy(available = false)) }
                    reportError(error, "Inference error")
                }
                .collect(::onObservation)
        }
    }

    /** Integration of the prediction with the guard (runs on the main thread). */
    private fun onObservation(observation: AiObservation) {
        val prediction = observation.prediction
        val accessClass = prediction.accessClass
        val threat = assessAiThreat(prediction, observation.peakLux, guard.settings.value)

        // "Anomaly" -> actuator: the alarm only when the model confidence is high enough (set by the user)
        guard.onAiResult(threat.raisesAlarm, threat.confidentClass)
        // The event is ongoing -> more frequent DB records: once per 1 s instead of 5 s
        recordIntervalMs = if (threat.isThreat) RecordingConfig.INTERVAL_FAST_MS else RecordingConfig.INTERVAL_MS

        var event = currentState.ai.lastEvent
        if (accessClass != lastAccessClass) {
            lastAccessClass = accessClass
            AppLog.i(TAG, "AI: ${accessClass.name} (${(prediction.confidence * 100).toInt()}%)")
            if (accessClass != AccessClass.CLOSED) {
                event = "${TimeFormatter.time(clock.currentTimeMillis())} ${accessClass.name}"
                // FLICKER - only a log record, no alarm (false-positive filter)
                guard.logEvent(EventTypes.AI_PREFIX + accessClass.name, EventTypes.SOURCE_AI)
            }
        }
        setState {
            copy(ai = ai.copy(prediction = prediction, recordIntervalMs = recordIntervalMs, lastEvent = event))
        }
    }

    override fun onCleared() {
        guard.shutdown()        // the siren and the flashlight must not stay on
        classifier.close()      // frees the native memory of the TFLite interpreter
    }
}
