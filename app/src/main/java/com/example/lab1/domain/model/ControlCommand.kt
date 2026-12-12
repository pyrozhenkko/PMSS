package com.example.lab1.domain.model

/** Control command from the cloud (the devices/{deviceId}/control branch). */
data class ControlCommand(
    val alarm: Boolean = false,
    val flashlight: Boolean = false,
    val armed: Boolean = true,
    val ledStatus: LedStatus = LedStatus.OFF
)
