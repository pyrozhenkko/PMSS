package com.example.lab1.presentation.settings

import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.model.formatLux
import com.example.lab1.domain.validation.GuardSettingsInput

/** The texts of the numeric fields; they stay text until the user presses Apply and they pass the check. */
data class SettingsForm(
    val openThreshold: String,
    val closeThreshold: String,
    val confirmMs: String,
    val aiConfidencePercent: String
) {
    fun toInput() = GuardSettingsInput(openThreshold, closeThreshold, confirmMs, aiConfidencePercent)

    companion object {
        fun from(settings: GuardSettings) = SettingsForm(
            openThreshold = settings.openThreshold.formatLux(),
            closeThreshold = settings.closeThreshold.formatLux(),
            confirmMs = settings.confirmMs.toString(),
            aiConfidencePercent = settings.aiConfidencePercent.toString()
        )
    }
}
