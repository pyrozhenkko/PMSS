package com.example.lab1.presentation.control

/** Action - what the user can do on this screen. */
sealed interface ControlAction {
    data class SetArmed(val armed: Boolean) : ControlAction
    data class SetFlashlight(val enabled: Boolean) : ControlAction
    data class SetAlarm(val enabled: Boolean) : ControlAction
    data object ResetAlarm : ControlAction
}
