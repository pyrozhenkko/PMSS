package com.example.lab1.data.mapper

import com.example.lab1.data.local.db.entity.ScenarioRuleEntity
import com.example.lab1.data.local.db.entity.SensorRecordEntity
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.domain.model.SensorReading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {

    @Test
    fun sensorRecord_entityToDomain() {
        val entity = SensorRecordEntity(7, 1000L, 12.5f, actionTriggered = true, state = "OPEN", synced = true)
        val record = entity.toDomain()
        assertEquals(7L, record.id)
        assertEquals(12.5f, record.sensorValue, 0f)
        assertEquals(SafeState.OPEN, record.state)
        assertEquals(true, record.synced)
    }

    @Test
    fun sensorRecord_unknownStateIsReadAsClosed() {
        assertEquals(SafeState.CLOSED, SensorRecordEntity(1, 1L, 1f, false, "BROKEN").toDomain().state)
    }

    @Test
    fun reading_toEntityIsNotSyncedYet() {
        val entity = SensorReading(30f, SafeState.OPEN, actionTriggered = true, timestamp = 55L).toEntity()
        assertEquals(0L, entity.id)
        assertEquals(55L, entity.timestamp)
        assertEquals("OPEN", entity.state)
        assertFalse(entity.synced)
    }

    @Test
    fun entity_toDtoCarriesTheDeviceId() {
        val dto = SensorRecordEntity(1, 99L, 4f, false, "CLOSED").toDto("dev-1")
        assertEquals("dev-1", dto.deviceId)
        assertEquals(99L, dto.timestamp)
        assertEquals(4f, dto.value, 0f)
        assertEquals("CLOSED", dto.state)
    }

    @Test
    fun rule_roundTrip() {
        val rule = ScenarioRule(3, ScenarioCondition.LUX_BELOW, 7.5f, AccessClass.OPENED, ScenarioAction.FLASHLIGHT, false)
        assertEquals(rule, rule.toEntity().toDomainOrNull())
    }

    @Test
    fun rule_unknownConditionOrActionIsSkipped() {
        val good = ScenarioRuleEntity(1, "LUX_ABOVE", 10f, "TAMPERING", "VIBRATION", true)
        assertNull(good.copy(condition = "FUTURE_CONDITION").toDomainOrNull())
        assertNull(good.copy(action = "FUTURE_ACTION").toDomainOrNull())
    }

    @Test
    fun rule_unknownAiClassFallsBackToTampering() {
        val entity = ScenarioRuleEntity(1, "AI_CLASS", 0f, "???", "BLE_ALARM", true)
        assertEquals(AccessClass.TAMPERING, entity.toDomainOrNull()?.aiClass)
    }
}
