package com.example.lab1.presentation.ble.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.config.BleConfig
import com.example.lab1.domain.model.BleDevice
import com.example.lab1.presentation.theme.SafeBoxTheme

/** One scan result; a tap connects to the device. */
@Composable
fun DeviceCard(device: BleDevice, isConnected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val container = if (isConnected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceVariant
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(device.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(device.address, style = MaterialTheme.typography.bodySmall)
            }
            Text("${device.rssi} dBm")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceCardPreview() {
    SafeBoxTheme {
        DeviceCard(BleDevice(BleConfig.DEVICE_NAME, BleConfig.DEVICE_ADDRESS, -55), isConnected = true, onClick = {})
    }
}
