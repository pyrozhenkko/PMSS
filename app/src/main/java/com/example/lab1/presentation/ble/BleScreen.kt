package com.example.lab1.presentation.ble

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.config.BleConfig
import com.example.lab1.domain.model.BleDevice
import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.presentation.ble.components.BleCommandBar
import com.example.lab1.presentation.ble.components.BleTerminal
import com.example.lab1.presentation.ble.components.ConnectionStatusChip
import com.example.lab1.presentation.ble.components.DeviceCard
import com.example.lab1.presentation.theme.SafeBoxTheme

/**
 * "BLE" tab: scanning, device list, connection status, commands and the exchange terminal.
 * A pure function: State in, Action out.
 */
@Composable
fun BleScreen(
    state: BleState,
    onScanClick: () -> Unit,
    onAction: (BleAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onScanClick, enabled = !state.isScanning) { Text("Scan for devices") }
            Spacer(Modifier.width(12.dp))
            ConnectionStatusChip(state.status)
        }

        // The ProgressBar is visible only while scanning
        if (state.isScanning) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        Text(
            text = "Found devices (${state.devices.size}):",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(state.devices, key = { it.address }) { device ->
                DeviceCard(
                    device = device,
                    isConnected = state.connectedDevice == device,
                    onClick = { onAction(BleAction.Connect(device)) }
                )
            }
        }

        if (state.connectedDevice != null) {
            BleCommandBar(onAction = onAction, modifier = Modifier.padding(top = 8.dp))
        }

        Text(
            text = "Exchange terminal:",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
        )
        BleTerminal(lines = state.terminal, modifier = Modifier.weight(1f))
    }
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun BleScreenPreview() {
    val device = BleDevice(BleConfig.DEVICE_NAME, BleConfig.DEVICE_ADDRESS, -55)
    SafeBoxTheme {
        BleScreen(
            state = BleState(
                devices = listOf(device),
                connection = ConnectionState.Connected,
                connectedDevice = device,
                terminal = listOf("12:00:01.120  TX -> SafeBox-Lock-14 [5afe0003]: PING")
            ),
            onScanClick = {},
            onAction = {}
        )
    }
}
