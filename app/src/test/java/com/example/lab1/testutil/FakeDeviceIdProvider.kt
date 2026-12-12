package com.example.lab1.testutil

import com.example.lab1.domain.device.DeviceIdProvider

class FakeDeviceIdProvider(override val deviceId: String = "device-test") : DeviceIdProvider
