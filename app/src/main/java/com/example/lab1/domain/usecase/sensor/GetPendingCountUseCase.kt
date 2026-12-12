package com.example.lab1.domain.usecase.sensor

import com.example.lab1.domain.repository.SensorRepository
import javax.inject.Inject

/** How many readings wait for the network. */
class GetPendingCountUseCase @Inject constructor(private val repository: SensorRepository) {
    suspend operator fun invoke(): Int = repository.pendingCount()
}
