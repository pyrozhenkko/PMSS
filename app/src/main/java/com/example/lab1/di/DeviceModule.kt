package com.example.lab1.di

import com.example.lab1.data.device.AndroidLightSensorSource
import com.example.lab1.data.device.AndroidNetworkMonitor
import com.example.lab1.data.device.SharedPrefsDeviceIdProvider
import com.example.lab1.data.device.SmartActuator
import com.example.lab1.data.device.SystemClockProvider
import com.example.lab1.data.ml.TfLiteAccessClassifier
import com.example.lab1.domain.device.AccessClassifier
import com.example.lab1.domain.device.ActuatorController
import com.example.lab1.domain.device.Clock
import com.example.lab1.domain.device.DeviceIdProvider
import com.example.lab1.domain.device.LightSensorSource
import com.example.lab1.domain.device.NetworkMonitor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The phone hardware behind domain interfaces: a mock or a fake can be swapped in one line. */
@Module
@InstallIn(SingletonComponent::class)
abstract class DeviceModule {

    @Binds
    abstract fun bindLightSensor(impl: AndroidLightSensorSource): LightSensorSource

    @Binds
    abstract fun bindActuator(impl: SmartActuator): ActuatorController

    @Binds
    abstract fun bindNetworkMonitor(impl: AndroidNetworkMonitor): NetworkMonitor

    @Binds
    abstract fun bindDeviceId(impl: SharedPrefsDeviceIdProvider): DeviceIdProvider

    @Binds
    abstract fun bindClock(impl: SystemClockProvider): Clock

    /** Not a singleton: every owner (a ViewModel) gets its own interpreter and closes it itself. */
    @Binds
    abstract fun bindClassifier(impl: TfLiteAccessClassifier): AccessClassifier
}
