package com.example.lab1.testutil

import com.example.lab1.domain.model.BleDevice
import com.example.lab1.domain.repository.BleScanner
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeBleScanner(private val devices: List<BleDevice>, private val failWith: Throwable? = null) : BleScanner {
    override fun scan(): Flow<BleDevice> = flow {
        for (device in devices) {
            delay(100)
            emit(device)
        }
        failWith?.let { throw it }
    }
}
