package com.example.lab1.data.repository

import android.database.sqlite.SQLiteFullException
import com.example.lab1.core.coroutines.DispatcherProvider
import com.example.lab1.core.logging.AppLog
import com.example.lab1.core.util.suspendRunCatching
import com.example.lab1.data.local.db.dao.SensorRecordDao
import com.example.lab1.data.local.db.entity.SENSOR_RECORDS_TABLE
import com.example.lab1.data.local.db.entity.SensorRecordEntity
import com.example.lab1.data.mapper.toDomain
import com.example.lab1.data.mapper.toDto
import com.example.lab1.data.mapper.toEntity
import com.example.lab1.data.remote.CloudConfig
import com.example.lab1.data.remote.api.CloudApi
import com.example.lab1.domain.config.RecordingConfig
import com.example.lab1.domain.device.Clock
import com.example.lab1.domain.device.DeviceIdProvider
import com.example.lab1.domain.device.NetworkMonitor
import com.example.lab1.domain.error.DomainException
import com.example.lab1.domain.model.SensorReading
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

private const val TAG = "SafeBox/SensorRepository"

/**
 * The single place for the readings: the ViewModels do not know about Room or Retrofit,
 * they only call the domain interface. One instance per app, so all screens see the same data.
 * Business problems (no network, the cloud is not configured) are reported as DomainException,
 * technical ones (timeouts, JSON errors, I/O) travel on as they are and are logged with the stack trace.
 */
@Singleton
class SensorRepositoryImpl @Inject constructor(
    private val dao: SensorRecordDao,
    private val api: CloudApi,
    private val networkMonitor: NetworkMonitor,
    private val deviceIdProvider: DeviceIdProvider,
    private val config: CloudConfig,
    private val clock: Clock,
    private val dispatchers: DispatcherProvider
) : SensorRepository {

    private val uploadMutex = Mutex()     // one upload at a time: the order is kept and no row is sent twice

    override val chartRecords: Flow<List<SensorRecord>> =
        dao.observeLast(RecordingConfig.CHART_POINTS).mapRecords()

    override val alarmRecords: Flow<List<SensorRecord>> =
        dao.observeAlarms(RecordingConfig.ALARM_LOG_SIZE).mapRecords()

    override val recordCount: Flow<Int> = dao.observeCount()

    override val recentRecords: Flow<List<SensorRecord>> =
        dao.observeRecent(RecordingConfig.DASHBOARD_RECENT_RECORDS).mapRecords()

    override val pendingRecords: Flow<Int> = dao.observeUnsyncedCount()

    override suspend fun save(reading: SensorReading): Result<Unit> = withContext(dispatchers.io) {
        val record = reading.toEntity()
        if (!insertSafely(record)) return@withContext uploadDirectly(record)
        AppLog.d(TAG, "INSERT $SENSOR_RECORDS_TABLE: ${reading.lux} lux, actionTriggered=${reading.actionTriggered}")
        syncPending()
    }

    /**
     * The phone has run out of space. A security event matters more than old history,
     * so the oldest rows that are already in the cloud are deleted and the insert is retried.
     */
    private suspend fun insertSafely(record: SensorRecordEntity): Boolean = try {
        dao.insert(record)
        true
    } catch (e: SQLiteFullException) {
        val freed = dao.deleteOldestSynced(RecordingConfig.STORAGE_FULL_TRIM)
        AppLog.w(TAG, "Storage is full, deleted $freed oldest synced records", e)
        try {
            dao.insert(record)
            true
        } catch (e: SQLiteFullException) {
            AppLog.e(TAG, "Storage is still full, the reading is not saved locally", e)
            false
        }
    }

    /** The last resort: the record could not be stored, it goes to the cloud. */
    private suspend fun uploadDirectly(record: SensorRecordEntity): Result<Unit> = suspendRunCatching {
        if (!config.isConfigured || !networkMonitor.isOnline.value) {
            throw DomainException("Storage is full and there is no network: the reading was lost")
        }
        withTimeout(RecordingConfig.NETWORK_TIMEOUT_MS.milliseconds) {
            api.postReading(deviceIdProvider.deviceId, record.toDto(deviceIdProvider.deviceId), config.namespace)
        }
        Unit
    }.onFailure { AppLog.e(TAG, "Reading lost", it) }

    override suspend fun syncPending(): Result<Unit> = withContext(dispatchers.io) {
        uploadMutex.withLock {
            suspendRunCatching {
                if (!config.isConfigured) throw DomainException("The cloud is not configured (FIREBASE_DB_URL)")
                if (!networkMonitor.isOnline.value) throw DomainException("No Internet")
                // After a long offline period the queue is drained in batches, not only the first one
                do {
                    val batch = dao.unsynced(RecordingConfig.PENDING_QUEUE_MAX)
                    batch.forEach { record -> upload(record) }
                } while (batch.size == RecordingConfig.PENDING_QUEUE_MAX)
            }.onFailure {
                // a technical failure is an error: it is logged with the stack trace in release too
                if (it is DomainException) AppLog.w(TAG, "Upload skipped: ${it.message}", it)
                else AppLog.e(TAG, "Upload failed", it)
            }
        }
    }

    private suspend fun upload(record: SensorRecordEntity) {
        val deviceId = deviceIdProvider.deviceId
        val data = record.toDto(deviceId)
        withTimeout(RecordingConfig.NETWORK_TIMEOUT_MS.milliseconds) {
            val response = api.postReading(deviceId, data, config.namespace)
            api.putLatest(deviceId, data, config.namespace)
            AppLog.d(TAG, "POST readings -> ${response.name}: ${data.value} lux, ${data.state}")
        }
        dao.markSynced(record.id)      // marked only after the server has confirmed
    }

    override suspend fun pendingCount(): Int = withContext(dispatchers.io) { dao.countUnsynced() }

    override suspend fun cleanup() = withContext(dispatchers.io) {
        val deleted = dao.deleteOlderThan(clock.currentTimeMillis() - RecordingConfig.RETENTION_MS)
        if (deleted > 0) AppLog.d(TAG, "Deleted outdated records: $deleted")
    }

    private fun Flow<List<SensorRecordEntity>>.mapRecords(): Flow<List<SensorRecord>> =
        map { list -> list.map { it.toDomain() } }
}
