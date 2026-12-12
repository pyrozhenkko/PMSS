package com.example.lab1.domain.device

import kotlinx.coroutines.flow.Flow

/** The light sensor as the domain sees it: a Flow of lux values that lives while it is collected. */
interface LightSensorSource {
    /** false - the device has no light sensor, the UI must report it. */
    val isAvailable: Boolean

    fun readings(): Flow<Float>
}
