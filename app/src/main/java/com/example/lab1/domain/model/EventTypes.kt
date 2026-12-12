package com.example.lab1.domain.model

/** Types and sources of the security events written to the cloud log. */
object EventTypes {
    const val ALARM_ON = "ALARM_ON"
    const val ALARM_OFF = "ALARM_OFF"
    const val AI_PREFIX = "AI_"
    const val BLE_PREFIX = "BLE_"
    const val SCENARIO_PREFIX = "SCENARIO: "
    const val SOURCE_AI = "AI"
}
