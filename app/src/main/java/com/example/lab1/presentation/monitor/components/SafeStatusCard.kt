package com.example.lab1.presentation.monitor.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.model.formatLux
import com.example.lab1.presentation.common.StatusDot
import com.example.lab1.presentation.theme.SafeBoxTheme
import com.example.lab1.presentation.theme.extraColors

/** The scale of the light indicator, lux. */
private const val MAX_PROGRESS_LUX = 40f

/** The safe state and the light level - the first thing the owner looks at. */
@Composable
fun SafeStatusCard(isSafeBreached: Boolean, lightLevel: Float, modifier: Modifier = Modifier) {
    val accent = if (isSafeBreached) MaterialTheme.colorScheme.error else MaterialTheme.extraColors.success
    val container = if (isSafeBreached) MaterialTheme.colorScheme.errorContainer
    else MaterialTheme.extraColors.successContainer
    val title = if (isSafeBreached) "WARNING: Safe opened!" else "Safe closed"
    val subtitle = if (isSafeBreached) "Light detected inside" else "Darkness - all is well"

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusDot(accent)
                Text(title, style = MaterialTheme.typography.titleLarge, color = accent)
            }
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            Text("${lightLevel.formatLux()} lux", style = MaterialTheme.typography.displaySmall, color = accent)
            Text("Illuminance (TYPE_LIGHT)", style = MaterialTheme.typography.bodySmall)
            LinearProgressIndicator(
                progress = { (lightLevel / MAX_PROGRESS_LUX).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(10.dp),
                color = accent
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SafeStatusCardClosedPreview() {
    SafeBoxTheme { SafeStatusCard(isSafeBreached = false, lightLevel = 2.5f) }
}

@Preview(showBackground = true)
@Composable
private fun SafeStatusCardOpenPreview() {
    SafeBoxTheme { SafeStatusCard(isSafeBreached = true, lightLevel = 60f) }
}
