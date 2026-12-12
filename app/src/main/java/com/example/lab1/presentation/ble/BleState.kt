package com.example.lab1.presentation.ble

import com.example.lab1.domain.model.BleDevice
import com.example.lab1.domain.model.ConnectionState

/** State - everything the "BLE" screen shows. */
data class BleState(
    val devices: List<BleDevice> = emptyList(),
    val isScanning: Boolean = false,
    val connection: ConnectionState = ConnectionState.Idle,
    val connectedDevice: BleDevice? = null,
    val terminal: List<String> = emptyList()
) {
    /** The scanner and the connector are different objects, so the status chip combines them. */
    val status: ConnectionState get() = if (isScanning) ConnectionState.Scanning else connection
}
