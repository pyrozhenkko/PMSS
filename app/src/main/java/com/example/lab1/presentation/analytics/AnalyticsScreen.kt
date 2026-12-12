package com.example.lab1.presentation.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.config.RecordingConfig
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.presentation.analytics.components.AlarmRow
import com.example.lab1.presentation.analytics.components.LightLineChart
import com.example.lab1.presentation.theme.SafeBoxTheme

/**
 * "Analytics" tab: chart of the latest Room records and the alarm log.
 * The data is read from the local database, so the screen works without the Internet too.
 * A pure function of the State.
 */
@Composable
fun AnalyticsScreen(state: AnalyticsState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Illuminance in the safe, lux", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Last ${state.chartRecords.size} of ${state.totalRecords} records (max ${RecordingConfig.CHART_POINTS})",
            style = MaterialTheme.typography.bodySmall
        )
        LightLineChart(
            records = state.chartRecords,
            threshold = state.openThreshold,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .padding(vertical = 8.dp)
        )

        Text(
            text = "Alarm log (${state.alarmRecords.size}):",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        )
        if (state.alarmRecords.isEmpty()) {
            Text("No alarms yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(state.alarmRecords, key = { it.id }) { record -> AlarmRow(record) }
        }
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun AnalyticsScreenPreview() {
    val now = System.currentTimeMillis()
    val records = listOf(3f, 4f, 30f, 60f, 20f, 5f).mapIndexed { i, lux ->
        SensorRecord(id = i.toLong(), timestamp = now + i * 2000L, sensorValue = lux, actionTriggered = i == 2)
    }
    SafeBoxTheme {
        AnalyticsScreen(AnalyticsState(records, records.filter { it.actionTriggered }, totalRecords = 6))
    }
}
