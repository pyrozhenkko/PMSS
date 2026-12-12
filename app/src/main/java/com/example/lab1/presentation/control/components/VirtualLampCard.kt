package com.example.lab1.presentation.control.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.model.LedStatus
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.common.StatusDot
import com.example.lab1.presentation.theme.SafeBoxTheme
import com.example.lab1.presentation.theme.extraColors

/** A circle whose colour is set by the led_status value in Firebase. */
@Composable
fun VirtualLampCard(ledStatus: LedStatus, cloudControlAvailable: Boolean, modifier: Modifier = Modifier) {
    val color = when (ledStatus) {
        LedStatus.GREEN -> MaterialTheme.extraColors.success
        LedStatus.RED -> MaterialTheme.colorScheme.error
        LedStatus.OFF -> Color.LightGray
    }
    InfoCard(title = "Virtual lamp", modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusDot(color, Modifier.border(2.dp, Color.DarkGray, CircleShape), size = 72.dp)
            Spacer(Modifier.size(16.dp))
            Column {
                Text("control/led_status = \"${ledStatus.wireValue}\"", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = if (cloudControlAvailable) "Cloud control: connected" else "Cloud control: unavailable",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VirtualLampCardPreview() {
    SafeBoxTheme { VirtualLampCard(LedStatus.RED, cloudControlAvailable = true) }
}
