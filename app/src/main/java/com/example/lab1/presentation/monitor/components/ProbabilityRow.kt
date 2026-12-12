package com.example.lab1.presentation.monitor.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.presentation.theme.SafeBoxTheme
import kotlin.math.roundToInt

/** One bar of the model output: the class name, its probability as a bar and as a percentage. */
@Composable
fun ProbabilityRow(accessClass: AccessClass, probability: Float, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(accessClass.name, modifier = Modifier.width(96.dp), style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator(
            progress = { probability.coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(8.dp),
            color = accessClass.color(),
            drawStopIndicator = {}
        )
        Text(
            text = "${(probability * 100).roundToInt()}%",
            modifier = Modifier
                .width(44.dp)
                .padding(start = 6.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProbabilityRowPreview() {
    SafeBoxTheme { ProbabilityRow(AccessClass.OPENED, 0.92f) }
}
