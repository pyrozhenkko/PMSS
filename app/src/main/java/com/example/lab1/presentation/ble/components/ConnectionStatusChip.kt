package com.example.lab1.presentation.ble.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.presentation.common.StatusDot
import com.example.lab1.presentation.theme.SafeBoxTheme
import com.example.lab1.presentation.theme.extraColors

/** Status indicator: Connected - green, Error - red, in progress - blue, the rest - grey. */
@Composable
fun ConnectionStatusChip(state: ConnectionState, modifier: Modifier = Modifier) {
    val (label: String, color: Color) = when (state) {
        ConnectionState.Idle -> "Idle" to MaterialTheme.colorScheme.outline
        ConnectionState.Scanning -> "Scanning..." to MaterialTheme.colorScheme.primary
        ConnectionState.Connecting -> "Connecting..." to MaterialTheme.colorScheme.primary
        ConnectionState.Connected -> "Connected" to MaterialTheme.extraColors.success
        ConnectionState.DataTransfer -> "Data Transfer" to MaterialTheme.extraColors.success
        ConnectionState.Disconnected -> "Disconnected" to MaterialTheme.colorScheme.outline
        is ConnectionState.Error -> "Error" to MaterialTheme.colorScheme.error
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        StatusDot(color, size = 12.dp)
        Spacer(Modifier.width(6.dp))
        Text(text = label, color = color, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true)
@Composable
private fun ConnectionStatusChipPreview() {
    SafeBoxTheme { ConnectionStatusChip(ConnectionState.Connected) }
}
