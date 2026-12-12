package com.example.lab1.presentation.monitor

import com.example.lab1.domain.model.DashboardSnapshot
import com.example.lab1.domain.model.GuardState

/** State - everything the main screen (Dashboard) shows. */
data class MonitorState(
    val lightLevel: Float = 0f,
    val isRunning: Boolean = false,
    val sensorAvailable: Boolean = true,
    val isSafeBreached: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.Idle,
    val isOnline: Boolean = true,
    val deviceId: String = "",
    val ai: AiState = AiState(),
    val guard: GuardState = GuardState(),             // armed, alarm, command source, scenarios
    val dashboard: DashboardSnapshot = DashboardSnapshot()
)
