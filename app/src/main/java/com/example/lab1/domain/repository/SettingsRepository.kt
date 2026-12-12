package com.example.lab1.domain.repository

import com.example.lab1.domain.model.GuardSettings
import kotlinx.coroutines.flow.StateFlow

/** The user settings of the main guard. */
interface SettingsRepository {
    val settings: StateFlow<GuardSettings>

    suspend fun save(settings: GuardSettings)
}
