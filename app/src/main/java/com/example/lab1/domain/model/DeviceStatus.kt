package com.example.lab1.domain.model

/** Actual state of the device reported to the cloud. */
data class DeviceStatus(
    val alarm: Boolean,
    val flashlight: Boolean,
    val safeState: SafeState,
    val source: CommandSource
)
