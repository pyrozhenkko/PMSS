package com.example.lab1.domain.usecase

import com.example.lab1.domain.error.DomainException
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.usecase.settings.SaveGuardSettingsUseCase
import com.example.lab1.testutil.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SaveGuardSettingsUseCaseTest {

    private val repository = FakeSettingsRepository()
    private val save = SaveGuardSettingsUseCase(repository)

    @Test
    fun validSettings_areSaved() = runTest {
        val settings = GuardSettings(openThreshold = 100f, closeThreshold = 50f)
        save(settings)
        assertEquals(settings, repository.settings.value)
    }

    @Test
    fun settingsOutsideTheRanges_areRefused() = runTest {
        assertThrows(DomainException::class.java) {
            kotlinx.coroutines.runBlocking { save(GuardSettings(openThreshold = 5000f)) }
        }
        assertThrows(DomainException::class.java) {
            kotlinx.coroutines.runBlocking { save(GuardSettings(openThreshold = 15f, closeThreshold = 15f)) }
        }
        assertEquals(0, repository.saveCalls)
    }
}
