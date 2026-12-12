package com.example.lab1.data.mapper

import com.example.lab1.data.local.db.entity.SensorRecordEntity
import com.example.lab1.data.remote.dto.SensorDataDto
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.SensorReading
import com.example.lab1.domain.model.SensorRecord

/** A damaged value in the database must not crash the app: an unknown state is read as CLOSED. */
fun SensorRecordEntity.toDomain() = SensorRecord(
    id = id,
    timestamp = timestamp,
    sensorValue = sensorValue,
    actionTriggered = actionTriggered,
    state = SafeState.entries.firstOrNull { it.name == state } ?: SafeState.CLOSED,
    synced = synced
)

/** A new row is not synced yet: it goes to the cloud right after the INSERT or when the network is back. */
fun SensorReading.toEntity() = SensorRecordEntity(
    timestamp = timestamp,
    sensorValue = lux,
    actionTriggered = actionTriggered,
    state = safeState.name,
    synced = false
)

fun SensorRecordEntity.toDto(deviceId: String) = SensorDataDto(
    deviceId = deviceId,
    timestamp = timestamp,
    value = sensorValue,
    state = state
)
