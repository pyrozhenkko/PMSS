package com.example.lab1.presentation.settings

/** Action - what the user can do on this screen. */
sealed interface SettingsAction {
    data class SetOpenThreshold(val text: String) : SettingsAction
    data class SetCloseThreshold(val text: String) : SettingsAction
    data class SetConfirmMs(val text: String) : SettingsAction
    data class SetAiConfidence(val text: String) : SettingsAction
    data object Apply : SettingsAction
    data object ResetToDefaults : SettingsAction
    data class SetOption(val option: GuardOption, val enabled: Boolean) : SettingsAction
}
