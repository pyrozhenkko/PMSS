package com.example.lab1.domain.usecase.sensor

import com.example.lab1.domain.model.SensorReading
import com.example.lab1.domain.repository.SensorRepository
import javax.inject.Inject

/** Saves a reading locally and sends it to the cloud when possible. */
class SaveSensorReadingUseCase @Inject constructor(private val repository: SensorRepository) {
    suspend operator fun invoke(reading: SensorReading): Result<Unit> = repository.save(reading)
}
