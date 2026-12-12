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
import com.example.lab1.core.util.TimeFormatter
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.common.StatusDot
import com.example.lab1.presentation.monitor.SyncStatus
import com.example.lab1.presentation.mvi.UiText
import com.example.lab1.presentation.theme.SafeBoxTheme
import com.example.lab1.presentation.theme.extraColors

/** "Cloud sync" indicator: green - the last request succeeded, red - an error, yellow - data waits in the queue. */
@Composable
fun CloudSyncCard(status: SyncStatus, isOnline: Boolean, deviceId: String, modifier: Modifier = Modifier) {
    val (color: Color, label: String) = when (status) {
        SyncStatus.Idle -> MaterialTheme.colorScheme.outline to "Waiting for data"
        SyncStatus.Syncing -> MaterialTheme.extraColors.warning to "Sending..."
        is SyncStatus.Synced -> MaterialTheme.extraColors.success to "Synced at ${TimeFormatter.time(status.at)}"
        is SyncStatus.Pending -> MaterialTheme.extraColors.warning to "Pending - ${status.count} queued"
        is SyncStatus.Error ->
            MaterialTheme.colorScheme.error to "${status.reason.asString()} - ${status.queued} queued, will retry"
    }
    InfoCard(title = "Cloud sync", modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatusDot(color)
            Column {
                Text(label, color = color, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "Network: ${if (isOnline) "online" else "offline"} - ID: $deviceId",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CloudSyncCardPendingPreview() {
    SafeBoxTheme { CloudSyncCard(SyncStatus.Pending(3), isOnline = false, deviceId = "safebox-1a2b3c4d") }
}

@Preview(showBackground = true)
@Composable
private fun CloudSyncCardErrorPreview() {
    SafeBoxTheme {
        CloudSyncCard(
            SyncStatus.Error(UiText.Plain("Something went wrong"), queued = 2),
            isOnline = true,
            deviceId = "safebox-1a2b3c4d"
        )
    }
}
