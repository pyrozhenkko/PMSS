package com.example.lab1.presentation.settings

/** The switches of the main guard on the Settings screen. */
enum class GuardOption(val title: String, val hint: String) {
    AI_ALARM("AI can raise the alarm", "The on-device model may start the alarm on its own"),
    SIREN("Siren and vibration", "What the alarm switches on: sound and the vibration motor"),
    FLASHLIGHT("Flashlight", "The floodlight turns on together with the alarm"),
    BLE_ALARM("BLE hub ALARM_ON", "The alarm is also sent to the connected BLE lock")
}
