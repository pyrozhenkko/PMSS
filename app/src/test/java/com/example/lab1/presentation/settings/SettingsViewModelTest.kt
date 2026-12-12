package com.example.lab1.presentation.settings

import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.usecase.settings.SaveGuardSettingsUseCase
import com.example.lab1.domain.usecase.settings.ValidateGuardSettingsUseCase
import com.example.lab1.presentation.mvi.UiEvent
import com.example.lab1.presentation.mvi.UiText
import com.example.lab1.testutil.MviTestBase
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsViewModelTest : MviTestBase() {

    private fun createViewModel() = SettingsViewModel(
        settings, ValidateGuardSettingsUseCase(), SaveGuardSettingsUseCase(settings)
    ).track()

    @Test
    fun startsWithTheSavedValues() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        val state = viewModel.state.value
        assertEquals(SettingsForm("15", "10", "500", "70"), state.form)
        assertFalse(state.isDirty)
        assertFalse(state.canApply)
        assertFalse(state.errors.hasErrors)
    }

    @Test
    fun typing_isFilteredToNumbers() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(SettingsAction.SetOpenThreshold("2a0,5-"))
        viewModel.onAction(SettingsAction.SetConfirmMs("1,2e3"))
        assertEquals("20.5", viewModel.state.value.form.openThreshold)
        assertEquals("123", viewModel.state.value.form.confirmMs)
    }

    @Test
    fun validChange_canBeApplied_andReachesTheRepository() = vmTest {
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.onAction(SettingsAction.SetOpenThreshold("100"))
        viewModel.onAction(SettingsAction.SetCloseThreshold("60"))
        assertTrue(viewModel.state.value.canApply)

        viewModel.onAction(SettingsAction.Apply)
        runCurrent()

        assertEquals(100f, settings.settings.value.openThreshold, 0f)
        assertEquals(60f, settings.settings.value.closeThreshold, 0f)
        assertFalse(viewModel.state.value.isDirty)
        assertTrue(events.single() is UiEvent.Message)
    }

    @Test
    fun invalidValue_blocksApplyAndNothingIsSaved() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(SettingsAction.SetOpenThreshold("5000"))
        assertNotNull(viewModel.state.value.errors.openThreshold)
        assertFalse(viewModel.state.value.canApply)

        viewModel.onAction(SettingsAction.Apply)
        runCurrent()

        assertEquals(0, settings.saveCalls)
        assertEquals(15f, settings.settings.value.openThreshold, 0f)
    }

    @Test
    fun emptyField_isAnError() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(SettingsAction.SetConfirmMs(""))
        assertEquals("Enter a value", viewModel.state.value.errors.confirmMs)
    }

    @Test
    fun closeThresholdAboveOpening_isAnError_andFixingOpeningClearsIt() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(SettingsAction.SetCloseThreshold("40"))
        assertNotNull(viewModel.state.value.errors.closeThreshold)
        viewModel.onAction(SettingsAction.SetOpenThreshold("100"))
        assertNull(viewModel.state.value.errors.closeThreshold)
    }

    @Test
    fun resetToDefaults_restoresEverything() = vmTest {
        settings.save(GuardSettings(openThreshold = 300f, closeThreshold = 200f, siren = false))
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(SettingsAction.ResetToDefaults)
        runCurrent()
        assertEquals(GuardSettings(), settings.settings.value)
        assertEquals("15", viewModel.state.value.form.openThreshold)
    }

    @Test
    fun switches_applyAtOnce() = vmTest {
        val viewModel = createViewModel()
        GuardOption.entries.forEach { option -> viewModel.onAction(SettingsAction.SetOption(option, false)) }
        runCurrent()
        val saved = settings.settings.value
        assertFalse(saved.aiAlarm)
        assertFalse(saved.siren)
        assertFalse(saved.flashlight)
        assertFalse(saved.bleAlarm)
    }

    @Test
    fun externalChange_isShownWhileTheFormIsUntouched_butDoesNotOverwriteTyping() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        settings.save(GuardSettings(openThreshold = 50f, closeThreshold = 30f))
        runCurrent()
        assertEquals("50", viewModel.state.value.form.openThreshold)

        viewModel.onAction(SettingsAction.SetConfirmMs("900"))
        settings.save(GuardSettings(openThreshold = 70f, closeThreshold = 40f))
        runCurrent()
        assertEquals("900", viewModel.state.value.form.confirmMs)
        assertTrue(viewModel.state.value.isDirty)
    }

    @Test
    fun message_afterApplyNamesTheThresholds() = vmTest {
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.onAction(SettingsAction.SetOpenThreshold("20.5"))
        viewModel.onAction(SettingsAction.Apply)
        runCurrent()
        val text = ((events.single() as UiEvent.Message).text as UiText.Plain).value
        assertTrue(text.contains("20.5"))
    }
}
