package com.example.lab1.domain.usecase.sensor

import com.example.lab1.domain.device.ActuatorController
import com.example.lab1.domain.model.DashboardSnapshot
import com.example.lab1.domain.repository.BleConnector
import com.example.lab1.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** The dashboard gathers the live state of all modules into one snapshot. */
class ObserveDashboardUseCase @Inject constructor(
    private val sensorRepository: SensorRepository,
    private val bleConnector: BleConnector,
    private val actuator: ActuatorController
) {
    operator fun invoke(): Flow<DashboardSnapshot> = combine(
        sensorRepository.recentRecords,
        sensorRepository.pendingRecords,
        bleConnector.state,
        actuator.state,
        ::DashboardSnapshot
    )
}
