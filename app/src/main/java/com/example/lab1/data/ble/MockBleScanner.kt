package com.example.lab1.data.ble

import com.example.lab1.core.logging.AppLog
import com.example.lab1.domain.config.BleConfig
import com.example.lab1.domain.model.BleDevice
import com.example.lab1.domain.model.BleUuids
import com.example.lab1.domain.repository.BleScanner
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

private const val TAG = "SafeBox/MockBleScanner"

// A foreign beacon that is always "on the air" next to our device
private const val BEACON_NAME = "Unknown Beacon"
private const val BEACON_ADDRESS = "4C:21:9F:0A:77:E2"
private const val BEACON_RSSI = -88
private const val SAFE_BOX_RSSI = -55

/** Imitates BluetoothLeScanner: devices "appear" on the air with a delay. */
class MockBleScanner @Inject constructor() : BleScanner {

    override fun scan(): Flow<BleDevice> = flow {
        AppLog.d(TAG, "Scan started, filter service=${BleUuids.SERVICE}")
        // The foreign beacon answers faster - real air always has some "noise"
        delay((MockBleTimings.SCAN_DURATION_MS / 2).milliseconds)
        emit(BleDevice(BEACON_NAME, BEACON_ADDRESS, BEACON_RSSI))
        // Our virtual IoT device is found 2 seconds after the start
        delay((MockBleTimings.SCAN_DURATION_MS / 2).milliseconds)
        val safeBox = BleDevice(BleConfig.DEVICE_NAME, BleConfig.DEVICE_ADDRESS, SAFE_BOX_RSSI)
        AppLog.d(TAG, "Found ${safeBox.name} (${safeBox.address}) rssi=${safeBox.rssi} dBm")
        emit(safeBox)
    }
}
