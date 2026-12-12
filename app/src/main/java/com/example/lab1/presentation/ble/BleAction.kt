package com.example.lab1.presentation.ble

import com.example.lab1.domain.model.BleDevice

/** Action - what the user can do on this screen. */
sealed interface BleAction {
    data object Scan : BleAction
    data object PermissionDenied : BleAction
    data class Connect(val device: BleDevice) : BleAction
    data object Disconnect : BleAction
    data class SendCommand(val command: String) : BleAction
}
