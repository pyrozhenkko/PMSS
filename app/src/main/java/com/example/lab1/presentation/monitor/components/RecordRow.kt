package com.example.lab1.presentation.monitor.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.core.util.TimeFormatter
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.domain.model.formatLux
import com.example.lab1.presentation.theme.SafeBoxTheme
import com.example.lab1.presentation.theme.extraColors

/** One database row: the time, the light level, the safe state and whether it has reached the cloud. */
@Composable
fun RecordRow(record: SensorRecord, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "${TimeFormatter.time(record.timestamp)}  ${record.sensorValue.formatLux().padStart(6)} lux  " +
                record.state.name.padEnd(6),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (record.actionTriggered) FontWeight.Bold else FontWeight.Normal,
            color = if (record.actionTriggered) MaterialTheme.colorScheme.error else Color.Unspecified,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = if (record.synced) "cloud ok" else "queued",
            color = if (record.synced) MaterialTheme.extraColors.success else MaterialTheme.extraColors.warning,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RecordRowPreview() {
    SafeBoxTheme {
        RecordRow(
            SensorRecord(1, System.currentTimeMillis(), 42.5f, actionTriggered = true, state = SafeState.OPEN, synced = false)
        )
    }
}
