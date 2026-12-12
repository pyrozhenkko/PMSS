package com.example.lab1.testutil

import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeSettingsRepository(initial: GuardSettings = GuardSettings()) : SettingsRepository {
    private val _settings = MutableStateFlow(initial)
    override val settings: StateFlow<GuardSettings> = _settings

    var saveCalls = 0
        private set

    override suspend fun save(settings: GuardSettings) {
        saveCalls++
        _settings.value = settings
    }
}
