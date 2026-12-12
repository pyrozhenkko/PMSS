package com.example.lab1.presentation.settings

import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.model.formatLux
import com.example.lab1.domain.repository.SettingsRepository
import com.example.lab1.domain.usecase.settings.SaveGuardSettingsUseCase
import com.example.lab1.domain.usecase.settings.ValidateGuardSettingsUseCase
import com.example.lab1.domain.validation.GuardSettingsErrors
import com.example.lab1.domain.validation.GuardSettingsValidation
import com.example.lab1.domain.validation.NumberInput
import com.example.lab1.presentation.mvi.MviViewModel
import com.example.lab1.presentation.mvi.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

/**
 * The "Settings" screen: the thresholds and the switches of the main guard. A number never reaches the guard
 * unchecked: the text is filtered while typing, validated on every change and validated again on Apply.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val validate: ValidateGuardSettingsUseCase,
    private val saveSettings: SaveGuardSettingsUseCase
) : MviViewModel<SettingsState, SettingsAction>(
    SettingsState(saved = settingsRepository.settings.value, form = SettingsForm.from(settingsRepository.settings.value))
) {
    private val optionMutex = Mutex()

    init {
        // The settings can also change from outside this screen; an untouched form follows them
        launchSafely {
            settingsRepository.settings.collect { settings ->
                setState {
                    val follows = !isDirty
                    copy(saved = settings, form = if (follows) SettingsForm.from(settings) else form)
                        .let { it.copy(errors = validateForm(it.form)) }
                }
            }
        }
    }

    override fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.SetOpenThreshold ->
                updateForm { copy(openThreshold = NumberInput.filterDecimal(action.text)) }
            is SettingsAction.SetCloseThreshold ->
                updateForm { copy(closeThreshold = NumberInput.filterDecimal(action.text)) }
            is SettingsAction.SetConfirmMs -> updateForm { copy(confirmMs = NumberInput.filterInteger(action.text)) }
            is SettingsAction.SetAiConfidence ->
                updateForm { copy(aiConfidencePercent = NumberInput.filterInteger(action.text)) }
            SettingsAction.Apply -> apply()
            SettingsAction.ResetToDefaults -> save(GuardSettings(), UiText.Plain("Settings reset to the defaults"))
            is SettingsAction.SetOption -> saveOption(action.option, action.enabled)
        }
    }

    private fun updateForm(change: SettingsForm.() -> SettingsForm) = setState {
        val newForm = form.change()
        copy(form = newForm, errors = validateForm(newForm))
    }

    private fun validateForm(form: SettingsForm): GuardSettingsErrors =
        (validate(form.toInput()) as? GuardSettingsValidation.Invalid)?.errors ?: GuardSettingsErrors()

    private fun apply() {
        val result = validate(currentState.form.toInput())
        if (result is GuardSettingsValidation.Invalid) {
            setState { copy(errors = result.errors) }
            return
        }
        result as GuardSettingsValidation.Valid
        val settings = currentState.saved.copy(
            openThreshold = result.openThreshold,
            closeThreshold = result.closeThreshold,
            confirmMs = result.confirmMs,
            aiConfidencePercent = result.aiConfidencePercent
        )
        save(
            settings,
            UiText.Plain(
                "Opens above ${result.openThreshold.formatLux()} lux, closes below ${result.closeThreshold.formatLux()} lux"
            )
        )
    }

    private fun save(settings: GuardSettings, message: UiText? = null) {
        launchSafely {
            saveSettings(settings)
            message?.let(::showMessage)
        }
    }

    /** Quick taps on different switches must not overwrite each other: every change starts from the latest saved value. */
    private fun saveOption(option: GuardOption, enabled: Boolean) {
        launchSafely {
            optionMutex.withLock { saveSettings(setOption(settingsRepository.settings.value, option, enabled)) }
        }
    }

    private fun setOption(settings: GuardSettings, option: GuardOption, enabled: Boolean) = when (option) {
        GuardOption.AI_ALARM -> settings.copy(aiAlarm = enabled)
        GuardOption.SIREN -> settings.copy(siren = enabled)
        GuardOption.FLASHLIGHT -> settings.copy(flashlight = enabled)
        GuardOption.BLE_ALARM -> settings.copy(bleAlarm = enabled)
    }
}
