package com.example.lab1.domain.model

import com.example.lab1.domain.config.GuardConfig

/** What the Analytics screen reads from the local database. */
data class AnalyticsSnapshot(
    val chartRecords: List<SensorRecord> = emptyList(),
    val alarmRecords: List<SensorRecord> = emptyList(),
    val totalRecords: Int = 0,
    val openThreshold: Float = GuardConfig.OPEN_THRESHOLD_DEFAULT_LUX
)
