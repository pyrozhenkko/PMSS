package com.example.lab1.presentation.monitor

import com.example.lab1.domain.config.RecordingConfig
import com.example.lab1.domain.model.Prediction

/** State of the "AI Insights" block. */
data class AiState(
    val available: Boolean = false,
    val prediction: Prediction? = null,
    val recordIntervalMs: Long = RecordingConfig.INTERVAL_MS,
    val lastEvent: String? = null
)
