package com.example.lab1.data.local.prefs

import android.content.SharedPreferences
import com.example.lab1.domain.model.GuardSettings
import javax.inject.Inject

/**
 * The settings of the main guard in SharedPreferences (a few values, no table needed).
 * What is read is always sanitized: a damaged or foreign value falls back into the allowed range.
 */
class GuardSettingsStorage @Inject constructor(@GuardPrefs private val prefs: SharedPreferences) {

    fun load(): GuardSettings {
        val default = GuardSettings()
        // An older version stored only the opening threshold; the closing one then follows the old 2/3 ratio
        val open = prefs.getFloatSafely(KEY_OPEN, default.openThreshold)
        val close = if (prefs.contains(KEY_CLOSE)) {
            prefs.getFloatSafely(KEY_CLOSE, default.closeThreshold)
        } else {
            open * default.closeThreshold / default.openThreshold
        }
        return GuardSettings(
            openThreshold = open,
            closeThreshold = close,
            confirmMs = prefs.getLongSafely(KEY_CONFIRM, default.confirmMs),
            aiConfidencePercent = prefs.getIntSafely(KEY_CONFIDENCE, default.aiConfidencePercent),
            aiAlarm = prefs.getBooleanSafely(KEY_AI, default.aiAlarm),
            siren = prefs.getBooleanSafely(KEY_SIREN, default.siren),
            flashlight = prefs.getBooleanSafely(KEY_FLASHLIGHT, default.flashlight),
            bleAlarm = prefs.getBooleanSafely(KEY_BLE, default.bleAlarm)
        ).sanitized()
    }

    fun save(settings: GuardSettings) {
        prefs.edit()
            .putFloat(KEY_OPEN, settings.openThreshold)
            .putFloat(KEY_CLOSE, settings.closeThreshold)
            .putLong(KEY_CONFIRM, settings.confirmMs)
            .putInt(KEY_CONFIDENCE, settings.aiConfidencePercent)
            .putBoolean(KEY_AI, settings.aiAlarm)
            .putBoolean(KEY_SIREN, settings.siren)
            .putBoolean(KEY_FLASHLIGHT, settings.flashlight)
            .putBoolean(KEY_BLE, settings.bleAlarm)
            .apply()
    }

    // A value of another type under the same key throws ClassCastException - the default is used instead
    private fun SharedPreferences.getFloatSafely(key: String, default: Float) =
        runCatching { getFloat(key, default) }.getOrDefault(default)

    private fun SharedPreferences.getLongSafely(key: String, default: Long) =
        runCatching { getLong(key, default) }.getOrDefault(default)

    private fun SharedPreferences.getIntSafely(key: String, default: Int) =
        runCatching { getInt(key, default) }.getOrDefault(default)

    private fun SharedPreferences.getBooleanSafely(key: String, default: Boolean) =
        runCatching { getBoolean(key, default) }.getOrDefault(default)

    companion object {
        const val PREFS_NAME = "guard_settings"
        private const val KEY_OPEN = "open_threshold"
        private const val KEY_CLOSE = "close_threshold"
        private const val KEY_CONFIRM = "confirm_ms"
        private const val KEY_CONFIDENCE = "ai_confidence_percent"
        private const val KEY_AI = "ai_alarm"
        private const val KEY_SIREN = "siren"
        private const val KEY_FLASHLIGHT = "flashlight"
        private const val KEY_BLE = "ble_alarm"
    }
}
