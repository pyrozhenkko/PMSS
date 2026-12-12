package com.example.lab1.domain.usecase.sensor

import com.example.lab1.domain.repository.SensorRepository
import javax.inject.Inject

/** Deletes records older than a day so the database does not grow without bound. */
class CleanupOldRecordsUseCase @Inject constructor(private val repository: SensorRepository) {
    suspend operator fun invoke() = repository.cleanup()
}
