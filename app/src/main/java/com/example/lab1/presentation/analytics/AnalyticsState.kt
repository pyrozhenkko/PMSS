package com.example.lab1.presentation.analytics

import com.example.lab1.domain.config.GuardConfig
import com.example.lab1.domain.model.SensorRecord

/** State - everything the "Analytics" screen shows. The screen only reads the data, so it has no actions. */
data class AnalyticsState(
    val chartRecords: List<SensorRecord> = emptyList(),
    val alarmRecords: List<SensorRecord> = emptyList(),
    val totalRecords: Int = 0,
    val openThreshold: Float = GuardConfig.OPEN_THRESHOLD_DEFAULT_LUX     // set by the user
)
