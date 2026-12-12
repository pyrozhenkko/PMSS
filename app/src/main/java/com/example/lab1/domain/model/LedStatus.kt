package com.example.lab1.domain.model

/** The virtual lamp controlled from the cloud; [wireValue] is what lies in the database. */
enum class LedStatus(val wireValue: String) {
    OFF("off"),
    GREEN("green"),
    RED("red");

    companion object {
        /** An unknown value from the cloud does not crash the app - the lamp is just off. */
        fun fromWire(value: String?): LedStatus = entries.firstOrNull { it.wireValue == value } ?: OFF
    }
}
