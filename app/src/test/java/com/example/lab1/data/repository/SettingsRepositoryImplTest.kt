package com.example.lab1.data.repository

import com.example.lab1.data.local.prefs.GuardSettingsStorage
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.testutil.FakeSharedPreferences
import com.example.lab1.testutil.TestDispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsRepositoryImplTest {

    @Test
    fun save_updatesTheFlowAndThePersistentStorage() = runTest {
        val prefs = FakeSharedPreferences()
        val repository = SettingsRepositoryImpl(GuardSettingsStorage(prefs), TestDispatchers(StandardTestDispatcher(testScheduler)))
        assertEquals(GuardSettings(), repository.settings.value)

        val changed = GuardSettings(openThreshold = 200f, closeThreshold = 100f)
        repository.save(changed)

        assertEquals(changed, repository.settings.value)
        // a new repository (a restart of the app) reads the same values
        val restarted = SettingsRepositoryImpl(GuardSettingsStorage(prefs), TestDispatchers(StandardTestDispatcher(testScheduler)))
        assertEquals(changed, restarted.settings.value)
    }
}
