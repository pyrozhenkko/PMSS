package com.example.lab1.domain.usecase.sensor

import com.example.lab1.domain.model.AnalyticsSnapshot
import com.example.lab1.domain.repository.SensorRepository
import com.example.lab1.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** Room emits a new list after every INSERT, so the chart updates live. */
class ObserveAnalyticsUseCase @Inject constructor(
    private val sensorRepository: SensorRepository,
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<AnalyticsSnapshot> = combine(
        sensorRepository.chartRecords,
        sensorRepository.alarmRecords,
        sensorRepository.recordCount,
        settingsRepository.settings
    ) { chart, alarms, count, settings -> AnalyticsSnapshot(chart, alarms, count, settings.openThreshold) }
}
