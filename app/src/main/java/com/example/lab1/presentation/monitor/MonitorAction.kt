package com.example.lab1.presentation.monitor

/** Action - what the user (and MainScreen on resume/pause) can do here. */
sealed interface MonitorAction {
    data object Start : MonitorAction
    data object Stop : MonitorAction

    // Quick actuator control from the dashboard
    data class SetArmed(val armed: Boolean) : MonitorAction
    data class SetAlarm(val enabled: Boolean) : MonitorAction
    data class SetFlashlight(val enabled: Boolean) : MonitorAction
    data object ResetAlarm : MonitorAction
}
