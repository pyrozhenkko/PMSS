package com.example.lab1.di

import com.example.lab1.data.ble.MockBleConnector
import com.example.lab1.data.ble.MockBleScanner
import com.example.lab1.domain.repository.BleConnector
import com.example.lab1.domain.repository.BleScanner
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Lab 2: the virtual BLE device. A real BluetoothGatt implementation replaces the mock here, in one place. */
@Module
@InstallIn(SingletonComponent::class)
abstract class BleModule {

    @Binds
    abstract fun bindBleConnector(impl: MockBleConnector): BleConnector

    @Binds
    abstract fun bindBleScanner(impl: MockBleScanner): BleScanner
}
