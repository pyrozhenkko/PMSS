package com.example.lab1.data.device

import android.content.SharedPreferences
import com.example.lab1.data.local.prefs.DevicePrefs
import com.example.lab1.domain.device.DeviceIdProvider
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stable installation identifier: generated once and stored in SharedPreferences,
 * so the cloud can tell devices apart without access to the IMEI.
 */
@Singleton
class SharedPrefsDeviceIdProvider @Inject constructor(
    @DevicePrefs private val prefs: SharedPreferences
) : DeviceIdProvider {

    override val deviceId: String by lazy {
        prefs.getString(KEY, null) ?: "$ID_PREFIX${UUID.randomUUID().toString().take(ID_SUFFIX_LENGTH)}".also {
            prefs.edit().putString(KEY, it).apply()
        }
    }

    companion object {
        const val PREFS_NAME = "safebox_prefs"
        private const val KEY = "device_id"
        private const val ID_PREFIX = "safebox-"
        private const val ID_SUFFIX_LENGTH = 8
    }
}
