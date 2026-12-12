package com.example.lab1.domain.model

/** What a smart scenario does while its condition holds. */
enum class ScenarioAction(val title: String) {
    VIBRATION("vibration"),
    FLASHLIGHT("flashlight"),
    BLE_ALARM("BLE hub ALARM_ON"),
    CLOUD_EVENT("event to the cloud")
}
