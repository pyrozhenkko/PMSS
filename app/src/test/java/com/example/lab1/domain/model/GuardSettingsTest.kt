package com.example.lab1.domain.model

import com.example.lab1.domain.config.GuardConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuardSettingsTest {

    @Test
    fun defaults_areValid() {
        assertTrue(GuardSettings().isValid)
    }

    @Test
    fun aiConfidence_isAFraction() {
        assertEquals(0.7f, GuardSettings(aiConfidencePercent = 70).aiConfidenceMin, 0.0001f)
    }

    @Test
    fun sanitized_bringsOutOfRangeValuesBack() {
        val damaged = GuardSettings(
            openThreshold = 50_000f, closeThreshold = 900f, confirmMs = 1, aiConfidencePercent = 3
        ).sanitized()
        assertEquals(GuardConfig.OPEN_THRESHOLD_MAX_LUX, damaged.openThreshold, 0f)
        assertTrue(damaged.closeThreshold <= damaged.openThreshold - GuardConfig.MIN_HYSTERESIS_LUX)
        assertEquals(GuardConfig.OPEN_CONFIRM_MIN_MS, damaged.confirmMs)
        assertEquals(GuardConfig.AI_CONFIDENCE_MIN_PERCENT, damaged.aiConfidencePercent)
        assertTrue(damaged.isValid)
    }

    @Test
    fun sanitized_replacesNanAndInfinity() {
        val damaged = GuardSettings(openThreshold = Float.NaN, closeThreshold = Float.POSITIVE_INFINITY).sanitized()
        assertEquals(GuardConfig.OPEN_THRESHOLD_DEFAULT_LUX, damaged.openThreshold, 0f)
        assertEquals(GuardConfig.CLOSE_THRESHOLD_DEFAULT_LUX, damaged.closeThreshold, 0f)
    }

    @Test
    fun sanitized_keepsTheHysteresisWhenTheOpeningThresholdIsLow() {
        val settings = GuardSettings(openThreshold = 1f, closeThreshold = 10f).sanitized()
        assertEquals(0.5f, settings.closeThreshold, 0f)
    }

    @Test
    fun closeNotBelowOpen_isNotValid() {
        assertFalse(GuardSettings(openThreshold = 15f, closeThreshold = 15f).isValid)
        assertFalse(GuardSettings(openThreshold = 15f, closeThreshold = 20f).isValid)
    }

    @Test
    fun valuesInsideTheRanges_stayUntouched() {
        val settings = GuardSettings(openThreshold = 120f, closeThreshold = 80f, confirmMs = 2000, aiConfidencePercent = 90)
        assertEquals(settings, settings.sanitized())
    }
}
