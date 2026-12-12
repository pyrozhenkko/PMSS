package com.example.lab1.data.repository

import android.content.Context
import android.database.sqlite.SQLiteFullException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.lab1.core.coroutines.DefaultDispatcherProvider
import com.example.lab1.data.device.SystemClockProvider
import com.example.lab1.data.local.db.AppDatabase
import com.example.lab1.data.local.db.entity.SensorRecordEntity
import com.example.lab1.data.remote.CloudConfig
import com.example.lab1.data.remote.api.CloudApi
import com.example.lab1.domain.device.DeviceIdProvider
import com.example.lab1.domain.device.NetworkMonitor
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.SensorReading
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Lab 7: "what happens if the phone runs out of space for the database?" - checked on a real SQLite. */
@RunWith(AndroidJUnit4::class)
class StorageFullTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        // A tiny size limit of the database imitates a phone without free space
        db.openHelper.writableDatabase.query("PRAGMA max_page_count = 16").use { it.moveToFirst() }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun fullStorage_trimsSyncedHistoryAndKeepsTheNewEvent() = runBlocking {
        val dao = db.sensorRecordDao()
        var stored = 0
        try {
            while (true) {
                dao.insert(SensorRecordEntity(timestamp = stored.toLong(), sensorValue = 3f, actionTriggered = false, state = "CLOSED", synced = true))
                stored++
            }
        } catch (e: SQLiteFullException) {
            // the disk is full: the history fills the whole limit
        }

        val api = Retrofit.Builder()
            .baseUrl("http://localhost/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CloudApi::class.java)
        val repository = SensorRepositoryImpl(
            dao = dao,
            api = api,
            networkMonitor = object : NetworkMonitor {
                override val isOnline: StateFlow<Boolean> = MutableStateFlow(false)
            },
            deviceIdProvider = object : DeviceIdProvider {
                override val deviceId = "test"
            },
            config = CloudConfig(dbUrl = "", namespace = null),
            clock = SystemClockProvider(),
            dispatchers = DefaultDispatcherProvider()
        )

        // The alarm must be saved anyway, and the app must not crash
        repository.save(SensorReading(60f, SafeState.OPEN, actionTriggered = true))
        assertEquals(1, dao.countUnsynced())
        assertTrue(dao.observeCount().first() < stored)
        println("StorageFullTest: filled $stored rows, after the trim ${dao.observeCount().first()}")
    }
}
