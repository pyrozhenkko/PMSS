package com.example.lab1.domain.usecase

import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.model.Prediction
import com.example.lab1.domain.usecase.ai.AssessAiThreatUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AssessAiThreatUseCaseTest {

    private val assess = AssessAiThreatUseCase()
    private val settings = GuardSettings(openThreshold = 15f, aiConfidencePercent = 70)

    private fun prediction(accessClass: AccessClass, confidence: Float) =
        Prediction(accessClass, confidence, listOf(0f, 0f, 0f, 0f))

    @Test
    fun confidentOpeningWithRealLight_raisesTheAlarm() {
        val threat = assess(prediction(AccessClass.OPENED, 0.9f), peakLux = 60f, settings = settings)
        assertTrue(threat.isThreat)
        assertTrue(threat.raisesAlarm)
        assertEquals(AccessClass.OPENED, threat.confidentClass)
    }

    @Test
    fun openingWithDimLight_isAFalseAlarm() {
        // the model was trained on light of 20-500 lux: 11 lux is below the user's threshold of 15
        val threat = assess(prediction(AccessClass.OPENED, 0.95f), peakLux = 11f, settings = settings)
        assertFalse(threat.isThreat)
        assertFalse(threat.raisesAlarm)
        assertNull(threat.confidentClass)
    }

    @Test
    fun insecureOpening_raisesNoAlarmButIsStillAThreat() {
        val threat = assess(prediction(AccessClass.TAMPERING, 0.6f), peakLux = 60f, settings = settings)
        assertTrue(threat.isThreat)
        assertFalse(threat.isConfident)
        assertFalse(threat.raisesAlarm)
        assertNull(threat.confidentClass)
    }

    @Test
    fun confidenceLimit_isTheUsersSetting() {
        val strict = settings.copy(aiConfidencePercent = 95)
        assertFalse(assess(prediction(AccessClass.OPENED, 0.9f), 60f, strict).raisesAlarm)
        val relaxed = settings.copy(aiConfidencePercent = 50)
        assertTrue(assess(prediction(AccessClass.OPENED, 0.55f), 60f, relaxed).raisesAlarm)
    }

    @Test
    fun calmClasses_passToTheScenariosWhenConfident() {
        assertEquals(AccessClass.CLOSED, assess(prediction(AccessClass.CLOSED, 0.9f), 2f, settings).confidentClass)
        assertEquals(AccessClass.FLICKER, assess(prediction(AccessClass.FLICKER, 0.8f), 2f, settings).confidentClass)
        assertNull(assess(prediction(AccessClass.CLOSED, 0.4f), 2f, settings).confidentClass)
    }
}
