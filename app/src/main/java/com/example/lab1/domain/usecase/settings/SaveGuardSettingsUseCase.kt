package com.example.lab1.domain.usecase.settings

import com.example.lab1.domain.error.DomainException
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.repository.SettingsRepository
import javax.inject.Inject

/** The last line of defense: settings outside the allowed ranges never reach the guard. */
class SaveGuardSettingsUseCase @Inject constructor(private val repository: SettingsRepository) {

    suspend operator fun invoke(settings: GuardSettings) {
        if (!settings.isValid) throw DomainException("The settings are outside the allowed ranges")
        repository.save(settings)
    }
}
