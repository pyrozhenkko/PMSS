package com.example.lab1.domain.device

/** Stable installation identifier, so the cloud can tell devices apart. */
interface DeviceIdProvider {
    val deviceId: String
}
