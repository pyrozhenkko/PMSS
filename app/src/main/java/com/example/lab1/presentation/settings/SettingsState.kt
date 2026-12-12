package com.example.lab1.presentation.settings

import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.validation.GuardSettingsErrors

/** State - everything the "Settings" screen shows. */
data class SettingsState(
    val saved: GuardSettings = GuardSettings(),          // what the guard works with now
    val form: SettingsForm = SettingsForm.from(GuardSettings()),
    val errors: GuardSettingsErrors = GuardSettingsErrors()
) {
    /** The form differs from the saved values: there is something to apply. */
    val isDirty: Boolean get() = form != SettingsForm.from(saved)

    /** Apply is enabled only for a changed form without errors. */
    val canApply: Boolean get() = isDirty && !errors.hasErrors
}
