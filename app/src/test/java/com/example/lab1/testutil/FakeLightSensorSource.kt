package com.example.lab1.testutil

import com.example.lab1.domain.device.LightSensorSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

class FakeLightSensorSource(override val isAvailable: Boolean = true) : LightSensorSource {
    val flow = MutableSharedFlow<Float>(extraBufferCapacity = 16)
    override fun readings(): Flow<Float> = flow
}
