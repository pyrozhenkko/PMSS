package com.example.lab1.data.remote.firebase

import android.content.Context
import com.example.lab1.core.logging.AppLog
import com.example.lab1.data.remote.CloudConfig
import com.example.lab1.data.remote.CloudSchema
import com.example.lab1.domain.device.DeviceIdProvider
import com.example.lab1.domain.model.ControlCommand
import com.example.lab1.domain.model.DeviceStatus
import com.example.lab1.domain.model.LedStatus
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SafeBox/FirebaseControl"

// Placeholder credentials for manual Firebase initialization against the local emulator
private const val EMULATOR_APP_ID = "1:1:android:safeboxguardian"
private const val EMULATOR_API_KEY = "local-emulator"

/**
 * Cloud-to-Device: listens to the control branch through the Firebase SDK (WebSocket),
 * so a command from the console arrives instantly, without polling the server.
 */
@Singleton
class FirebaseControlSource @Inject constructor(
    @ApplicationContext context: Context,
    config: CloudConfig,
    deviceIdProvider: DeviceIdProvider
) {

    private val deviceRef: DatabaseReference? = try {
        // The local emulator receives the database name in the ns parameter
        val url = config.namespace
            ?.let { "${config.dbUrl}?${CloudSchema.NAMESPACE_PARAM}=$it" }
            ?: config.dbUrl
        val app = FirebaseApp.getApps(context).firstOrNull()      // present if google-services.json was added
            ?: FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId(EMULATOR_APP_ID)
                    .setApiKey(EMULATOR_API_KEY)
                    .setDatabaseUrl(url)
                    .build()
            )
        FirebaseDatabase.getInstance(app, url).getReference(CloudSchema.DEVICES).child(deviceIdProvider.deviceId)
    } catch (e: RuntimeException) {
        AppLog.e(TAG, "Firebase unavailable", e)
        null
    }

    val isAvailable: Boolean get() = deviceRef != null

    fun observe(): Flow<ControlCommand> {
        val ref = deviceRef?.child(CloudSchema.CONTROL) ?: return emptyFlow()
        return callbackFlow {
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        // First launch: create the branch so it is visible in the console
                        ref.setValue(defaultControl())
                        return
                    }
                    // A field of a wrong type in the database must not crash the app from a Firebase callback
                    val command = try {
                        parse(snapshot)
                    } catch (e: DatabaseException) {
                        AppLog.e(TAG, "Malformed control data, the command is ignored", e)
                        return
                    }
                    AppLog.d(TAG, "control changed: $command")
                    trySend(command)
                }

                override fun onCancelled(error: DatabaseError) {
                    AppLog.e(TAG, "Listener cancelled: ${error.message}", error.toException())
                }
            }
            ref.addValueEventListener(listener)
            // Unsubscribe when the collector is cancelled - otherwise the listener would live forever
            awaitClose { ref.removeEventListener(listener) }
        }
    }

    /** Alarm log in the events branch (a security event with its time and source). */
    fun logEvent(type: String, lux: Float, source: String) {
        deviceRef?.child(CloudSchema.EVENTS)?.push()?.setValue(
            mapOf(
                CloudSchema.FIELD_TYPE to type,
                CloudSchema.FIELD_LUX to lux,
                CloudSchema.FIELD_SOURCE to source,
                CloudSchema.FIELD_TIMESTAMP to System.currentTimeMillis()
            )
        )
    }

    /**
     * Device-to-Cloud: the actual state of the siren and the floodlight. It goes to its own branch,
     * not to control - otherwise the app would read its own report back as a command and the alarm would stick.
     */
    fun reportStatus(status: DeviceStatus) {
        deviceRef?.child(CloudSchema.STATUS)?.setValue(
            mapOf(
                CloudSchema.FIELD_ALARM to status.alarm,
                CloudSchema.FIELD_FLASHLIGHT to status.flashlight,
                CloudSchema.FIELD_SAFE_STATE to status.safeState.name,
                CloudSchema.FIELD_SOURCE to status.source.name,
                CloudSchema.FIELD_TIMESTAMP to System.currentTimeMillis()
            )
        )
    }

    fun setArmed(armed: Boolean) {
        deviceRef?.child(CloudSchema.CONTROL)?.child(CloudSchema.FIELD_ARMED)?.setValue(armed)
    }

    private fun parse(snapshot: DataSnapshot) = ControlCommand(
        alarm = snapshot.child(CloudSchema.FIELD_ALARM).getValue(Boolean::class.java) ?: false,
        flashlight = snapshot.child(CloudSchema.FIELD_FLASHLIGHT).getValue(Boolean::class.java) ?: false,
        armed = snapshot.child(CloudSchema.FIELD_ARMED).getValue(Boolean::class.java) ?: true,
        ledStatus = LedStatus.fromWire(snapshot.child(CloudSchema.FIELD_LED_STATUS).getValue(String::class.java))
    )

    private fun defaultControl() = mapOf(
        CloudSchema.FIELD_ALARM to false,
        CloudSchema.FIELD_FLASHLIGHT to false,
        CloudSchema.FIELD_ARMED to true,
        CloudSchema.FIELD_LED_STATUS to LedStatus.OFF.wireValue
    )
}
