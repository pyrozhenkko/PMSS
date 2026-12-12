package com.example.lab1.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScenarioRuleTest {

    private val luxRule = ScenarioRule(condition = ScenarioCondition.LUX_ABOVE, threshold = 10f, action = ScenarioAction.VIBRATION)

    @Test
    fun describe_luxRule() {
        assertEquals("IF lux > 10 THEN vibration", luxRule.describe())
    }

    @Test
    fun describe_keepsTheFraction() {
        assertEquals("IF lux < 7.5 THEN flashlight", luxRule.copy(condition = ScenarioCondition.LUX_BELOW, threshold = 7.5f, action = ScenarioAction.FLASHLIGHT).describe())
    }

    @Test
    fun describe_aiRule() {
        val rule = ScenarioRule(condition = ScenarioCondition.AI_CLASS, aiClass = AccessClass.OPENED, action = ScenarioAction.BLE_ALARM)
        assertEquals("IF AI = OPENED THEN BLE hub ALARM_ON", rule.describe())
    }

    @Test
    fun isSameAs_comparesTheConditionTheActionAndTheUsedField() {
        assertTrue(luxRule.isSameAs(luxRule.copy(id = 5, enabled = false)))
        assertFalse(luxRule.isSameAs(luxRule.copy(threshold = 11f)))
        assertFalse(luxRule.isSameAs(luxRule.copy(action = ScenarioAction.FLASHLIGHT)))
        assertFalse(luxRule.isSameAs(luxRule.copy(condition = ScenarioCondition.LUX_BELOW)))
    }

    @Test
    fun isSameAs_aiRuleIgnoresTheThreshold() {
        val ai = ScenarioRule(condition = ScenarioCondition.AI_CLASS, threshold = 1f, aiClass = AccessClass.TAMPERING, action = ScenarioAction.CLOUD_EVENT)
        assertTrue(ai.isSameAs(ai.copy(threshold = 99f)))
        assertFalse(ai.isSameAs(ai.copy(aiClass = AccessClass.OPENED)))
    }
}
