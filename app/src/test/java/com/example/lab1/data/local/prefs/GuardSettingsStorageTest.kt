package com.example.lab1.data.local.prefs

import com.example.lab1.domain.config.GuardConfig
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.testutil.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuardSettingsStorageTest {

    private val prefs = FakeSharedPreferences()
    private val storage = GuardSettingsStorage(prefs)

    @Test
    fun emptyStorage_givesTheDefaults() {
        assertEquals(GuardSettings(), storage.load())
    }

    @Test
    fun savedSettings_areReadBack() {
        val settings = GuardSettings(
            openThreshold = 120f, closeThreshold = 80f, confirmMs = 2000, aiConfidencePercent = 90,
            aiAlarm = false, siren = false, flashlight = false, bleAlarm = false
        )
        storage.save(settings)
        assertEquals(settings, storage.load())
    }

    @Test
    fun oldVersionWithOnlyTheOpeningThreshold_getsTheClosingOneBytTheOldRatio() {
        prefs.values["open_threshold"] = 30f
        val loaded = storage.load()
        assertEquals(30f, loaded.openThreshold, 0f)
        assertEquals(20f, loaded.closeThreshold, 0.001f)
    }

    @Test
    fun valueOfAnotherType_fallsBackToTheDefault() {
        prefs.values["open_threshold"] = "not a float"
        prefs.values["confirm_ms"] = 12     // an Int where a Long is expected
        prefs.values["siren"] = 1
        val loaded = storage.load()
        assertEquals(GuardConfig.OPEN_THRESHOLD_DEFAULT_LUX, loaded.openThreshold, 0f)
        assertEquals(GuardConfig.OPEN_CONFIRM_DEFAULT_MS, loaded.confirmMs)
        assertTrue(loaded.siren)
    }

    @Test
    fun damagedNumbers_areBroughtBackIntoTheRange() {
        prefs.values["open_threshold"] = Float.NaN
        prefs.values["close_threshold"] = 99_999f
        prefs.values["confirm_ms"] = 1L
        prefs.values["ai_confidence_percent"] = 1000
        val loaded = storage.load()
        assertTrue(loaded.isValid)
        assertEquals(GuardConfig.AI_CONFIDENCE_MAX_PERCENT, loaded.aiConfidencePercent)
    }
}
