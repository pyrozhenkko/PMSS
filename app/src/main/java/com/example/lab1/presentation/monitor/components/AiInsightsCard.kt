package com.example.lab1.presentation.monitor.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.Prediction
import com.example.lab1.presentation.common.InfoCard
import com.example.lab1.presentation.monitor.AiState
import com.example.lab1.presentation.theme.SafeBoxTheme
import kotlin.math.roundToInt

/** "AI Insights" block: real-time model prediction and the probabilities of all classes. */
@Composable
fun AiInsightsCard(state: AiState, modifier: Modifier = Modifier) {
    InfoCard(title = "AI Insights", modifier = modifier) {
        val prediction = state.prediction
        val muted = MaterialTheme.colorScheme.onSurfaceVariant
        when {
            !state.available -> Text("AI unavailable - threshold logic is active", color = muted)
            prediction == null -> Text("Collecting the data window (2 s)...", color = muted)
            else -> {
                Text(
                    text = "${prediction.accessClass.title} (${(prediction.confidence * 100).roundToInt()}%)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = prediction.accessClass.color()
                )
                AccessClass.entries.forEachIndexed { index, accessClass ->
                    ProbabilityRow(accessClass, prediction.probabilities.getOrElse(index) { 0f })
                }
                Text(
                    text = "DB record every ${state.recordIntervalMs / 1000} s" +
                        (state.lastEvent?.let { " - $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiInsightsCardPreview() {
    SafeBoxTheme {
        AiInsightsCard(
            AiState(
                available = true,
                prediction = Prediction(AccessClass.OPENED, 0.92f, listOf(0.01f, 0.05f, 0.92f, 0.02f)),
                lastEvent = "12:00:03 OPENED"
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AiInsightsCardUnavailablePreview() {
    SafeBoxTheme { AiInsightsCard(AiState(available = false)) }
}
