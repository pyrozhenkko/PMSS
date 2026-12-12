package com.example.lab1.presentation.analytics.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.core.util.TimeFormatter
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.domain.model.formatLux
import com.example.lab1.presentation.theme.SafeBoxTheme

/** One line of the alarm log. */
@Composable
fun AlarmRow(record: SensorRecord, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Alarm - ${TimeFormatter.dateTime(record.timestamp)}", color = MaterialTheme.colorScheme.onErrorContainer)
            Text("${record.sensorValue.formatLux()} lux", color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlarmRowPreview() {
    SafeBoxTheme {
        AlarmRow(SensorRecord(1, System.currentTimeMillis(), 42f, actionTriggered = true))
    }
}
