package com.example.lab1.di

import com.example.lab1.data.repository.CloudControlRepositoryImpl
import com.example.lab1.data.repository.ScenarioRepositoryImpl
import com.example.lab1.data.repository.SensorRepositoryImpl
import com.example.lab1.data.repository.SettingsRepositoryImpl
import com.example.lab1.domain.repository.CloudControlRepository
import com.example.lab1.domain.repository.ScenarioRepository
import com.example.lab1.domain.repository.SensorRepository
import com.example.lab1.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The only place that knows which implementation stands behind a domain repository. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindSensorRepository(impl: SensorRepositoryImpl): SensorRepository

    @Binds
    abstract fun bindCloudControlRepository(impl: CloudControlRepositoryImpl): CloudControlRepository

    @Binds
    abstract fun bindScenarioRepository(impl: ScenarioRepositoryImpl): ScenarioRepository

    @Binds
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
