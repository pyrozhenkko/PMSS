package com.example.lab1.presentation.monitor.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.config.BleConfig
import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.common.StatusDot
import com.example.lab1.presentation.theme.SafeBoxTheme
import com.example.lab1.presentation.theme.extraColors

/** The state of the BLE mock hub (the BLE screen controls it, the dashboard only shows it). */
@Composable
fun BleStatusCard(connection: ConnectionState, modifier: Modifier = Modifier) {
    val (color: Color, label: String) = when (connection) {
        ConnectionState.Connected, ConnectionState.DataTransfer ->
            MaterialTheme.extraColors.success to "Connected to ${BleConfig.DEVICE_NAME}"
        ConnectionState.Scanning -> MaterialTheme.extraColors.warning to "Scanning..."
        ConnectionState.Connecting -> MaterialTheme.extraColors.warning to "Connecting..."
        is ConnectionState.Error -> MaterialTheme.colorScheme.error to "Error - ${connection.reason}"
        ConnectionState.Idle, ConnectionState.Disconnected ->
            MaterialTheme.colorScheme.outline to "Not connected (BLE tab -> Scan)"
    }
    InfoCard(title = "BLE hub (mock)", modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatusDot(color)
            Column { Text(label, color = color, style = MaterialTheme.typography.bodyLarge) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BleStatusCardConnectedPreview() {
    SafeBoxTheme { BleStatusCard(ConnectionState.Connected) }
}

@Preview(showBackground = true)
@Composable
private fun BleStatusCardIdlePreview() {
    SafeBoxTheme { BleStatusCard(ConnectionState.Idle) }
}
