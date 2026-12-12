package com.example.lab1.presentation.monitor.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.config.RecordingConfig
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.theme.SafeBoxTheme

/** The last rows of Room. "queued" turns into "cloud ok" when the network is back. */
@Composable
fun RecentRecordsCard(records: List<SensorRecord>, pendingCount: Int, modifier: Modifier = Modifier) {
    InfoCard(
        title = "Last ${RecordingConfig.DASHBOARD_RECENT_RECORDS} records (Room) - not synced: $pendingCount",
        modifier = modifier
    ) {
        if (records.isEmpty()) {
            Text("No records yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        records.forEach { record -> RecordRow(record) }
    }
}

@Preview(showBackground = true)
@Composable
private fun RecentRecordsCardPreview() {
    val now = System.currentTimeMillis()
    SafeBoxTheme {
        RecentRecordsCard(
            records = listOf(
                SensorRecord(1, now, 60f, actionTriggered = true, state = SafeState.OPEN, synced = false),
                SensorRecord(2, now - 5000, 3f, actionTriggered = false, state = SafeState.CLOSED, synced = true)
            ),
            pendingCount = 1
        )
    }
}
