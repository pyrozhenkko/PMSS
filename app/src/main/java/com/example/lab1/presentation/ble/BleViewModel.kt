package com.example.lab1.presentation.ble

import com.example.lab1.R
import com.example.lab1.core.logging.AppLog
import com.example.lab1.core.util.TimeFormatter
import com.example.lab1.domain.model.BleUuids
import com.example.lab1.domain.device.Clock
import com.example.lab1.domain.guard.SafeGuard
import com.example.lab1.domain.model.BleDevice
import com.example.lab1.domain.model.BleProtocol
import com.example.lab1.domain.model.CommandSource
import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.domain.model.EventTypes
import com.example.lab1.domain.repository.BleConnector
import com.example.lab1.domain.repository.BleScanner
import com.example.lab1.presentation.mvi.MviViewModel
import com.example.lab1.presentation.mvi.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

private const val TAG = "SafeBox/BleViewModel"

/** The terminal keeps only the last lines: this bounds the memory and the number of lines the list redraws. */
private const val TERMINAL_MAX_LINES = 100

/** The "BLE" screen: scanning, connection to the virtual lock, commands and the exchange terminal. */
@HiltViewModel
class BleViewModel @Inject constructor(
    private val scanner: BleScanner,
    private val connector: BleConnector,
    private val guard: SafeGuard,
    private val clock: Clock
) : MviViewModel<BleState, BleAction>(BleState()) {

    private var scanJob: Job? = null

    init {
        // Notify from the device - into the terminal
        launchSafely { connector.incoming.collect { appendTerminal("RX <- $it") } }
        launchSafely {
            connector.state.collect { connection ->
                appendTerminal("STATE: ${stateLabel(connection)}")
                val lost = connection is ConnectionState.Disconnected || connection is ConnectionState.Error
                setState { copy(connection = connection, connectedDevice = if (lost) null else connectedDevice) }
            }
        }
        // The alarm of the safe also goes to the hub
        launchSafely { guard.bleCommands.collect(::send) }
    }

    override fun onAction(action: BleAction) {
        when (action) {
            BleAction.Scan -> startScan()
            BleAction.PermissionDenied -> {
                appendTerminal("ERR: BLUETOOTH_SCAN / BLUETOOTH_CONNECT permissions are missing")
                showMessage(UiText.of(R.string.msg_ble_permission))
            }
            is BleAction.Connect -> connect(action.device)
            BleAction.Disconnect -> connector.disconnect()
            is BleAction.SendCommand -> onCommand(action.command)
        }
    }

    private fun startScan() {
        if (currentState.isScanning) return
        scanJob = launchSafely {
            setState { copy(devices = emptyList(), isScanning = true) }
            appendTerminal("SCAN: searching for devices...")
            try {
                scanner.scan().collect { device ->
                    setState { copy(devices = devices + device) }
                    appendTerminal("FOUND: ${device.name} ${device.address} (${device.rssi} dBm)")
                }
            } finally {
                // also when the scan failed or was cancelled: the progress bar must not hang forever
                setState { copy(isScanning = false) }
            }
            appendTerminal("SCAN: finished, found ${currentState.devices.size}")
        }
    }

    private fun connect(device: BleDevice) {
        launchSafely {
            appendTerminal("CONNECT -> ${device.name}")
            connector.connect(device)
            if (connector.state.value is ConnectionState.Connected) {
                setState { copy(connectedDevice = device) }
                // A hub connected during an alarm gets ALARM_ON too, not only at the next change
                if (guard.state.value.hubAlarm) send(BleProtocol.CMD_ALARM_ON)
            }
        }
    }

    /**
     * ALARM_ON / ALARM_OFF also drive the alarm of the phone, so the button, the siren
     * and the virtual lock stay consistent; LOCK / UNLOCK go to the cloud log.
     */
    private fun onCommand(command: String) {
        val alarmBefore = guard.state.value.alarm
        when (command) {
            BleProtocol.CMD_ALARM_ON -> guard.setManualAlarm(true)
            BleProtocol.CMD_ALARM_OFF -> {
                guard.resetAlarm()
                // a cloud command may still force the alarm - the manual switch has priority over it
                if (guard.state.value.alarm) guard.setManualAlarm(false)
            }
            BleProtocol.CMD_LOCK, BleProtocol.CMD_UNLOCK ->
                guard.logEvent(EventTypes.BLE_PREFIX + command, CommandSource.MANUAL.name)
        }
        // If the alarm state changed, the guard has already sent the command to the hub through bleCommands
        if (guard.state.value.alarm == alarmBefore) send(command)
    }

    private fun send(command: String) {
        val target = currentState.connectedDevice
        if (target == null) {
            // A scenario command without a hub must not vanish silently
            appendTerminal("ERR: $command not sent - no hub connected")
            return
        }
        launchSafely {
            appendTerminal("TX -> ${target.name} [${BleUuids.short(BleUuids.COMMAND)}]: $command")
            val delivered = connector.sendData(command)
            if (!delivered) appendTerminal("ERR: $command not delivered")
        }
    }

    private fun appendTerminal(message: String) {
        AppLog.d(TAG, message)
        val line = "${TimeFormatter.timeMillis(clock.currentTimeMillis())}  $message"
        setState { copy(terminal = (terminal + line).takeLast(TERMINAL_MAX_LINES)) }
    }

    private fun stateLabel(state: ConnectionState): String = when (state) {
        is ConnectionState.Error -> "Error (${state.reason})"
        else -> state.toString()
    }

    override fun onCleared() {
        scanJob?.cancel()
        connector.disconnect()
    }
}
