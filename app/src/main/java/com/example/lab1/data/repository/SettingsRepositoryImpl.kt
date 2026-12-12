package com.example.lab1.data.repository

import com.example.lab1.core.coroutines.DispatcherProvider
import com.example.lab1.core.logging.AppLog
import com.example.lab1.data.local.prefs.GuardSettingsStorage
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SafeBox/SettingsRepository"

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val storage: GuardSettingsStorage,
    private val dispatchers: DispatcherProvider
) : SettingsRepository {

    private val _settings = MutableStateFlow(storage.load())
    override val settings: StateFlow<GuardSettings> = _settings.asStateFlow()

    override suspend fun save(settings: GuardSettings) = withContext(dispatchers.io) {
        _settings.value = settings         // SafeGuard applies the new values at once
        storage.save(settings)
        AppLog.d(TAG, "Guard settings saved: $settings")
    }
}
