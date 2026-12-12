package com.example.lab1.domain.repository

import com.example.lab1.domain.model.ControlCommand
import com.example.lab1.domain.model.DeviceStatus
import kotlinx.coroutines.flow.Flow

/** Cloud-to-Device commands, Device-to-Cloud status and the security event log. */
interface CloudControlRepository {
    val isAvailable: Boolean

    fun commands(): Flow<ControlCommand>

    fun logEvent(type: String, lux: Float, source: String)

    fun reportStatus(status: DeviceStatus)

    fun setArmed(armed: Boolean)
}
