package com.example.lab1.domain.repository

import com.example.lab1.domain.model.BleDevice
import kotlinx.coroutines.flow.Flow

/** Bluetooth scanner: devices "appear" on the air with a delay. */
interface BleScanner {
    fun scan(): Flow<BleDevice>
}
