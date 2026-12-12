package com.example.lab1.testutil

import com.example.lab1.domain.model.ControlCommand
import com.example.lab1.domain.model.DeviceStatus
import com.example.lab1.domain.repository.CloudControlRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

class FakeCloudControlRepository(override val isAvailable: Boolean = true) : CloudControlRepository {
    val commandFlow = MutableSharedFlow<ControlCommand>(extraBufferCapacity = 8)
    val events = mutableListOf<Triple<String, Float, String>>()
    val statuses = mutableListOf<DeviceStatus>()
    val armedValues = mutableListOf<Boolean>()

    override fun commands(): Flow<ControlCommand> = commandFlow

    override fun logEvent(type: String, lux: Float, source: String) {
        events += Triple(type, lux, source)
    }

    override fun reportStatus(status: DeviceStatus) {
        statuses += status
    }

    override fun setArmed(armed: Boolean) {
        armedValues += armed
    }
}
