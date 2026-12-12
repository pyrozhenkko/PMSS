package com.example.lab1.domain.usecase.sensor

import com.example.lab1.domain.repository.SensorRepository
import javax.inject.Inject

/** Sends everything that has not reached the cloud yet (called when the network is back). */
class SyncPendingRecordsUseCase @Inject constructor(private val repository: SensorRepository) {
    suspend operator fun invoke(): Result<Unit> = repository.syncPending()
}
