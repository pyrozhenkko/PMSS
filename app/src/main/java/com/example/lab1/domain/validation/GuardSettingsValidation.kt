package com.example.lab1.domain.validation

/** Outcome of checking the whole Settings form at once. */
sealed interface GuardSettingsValidation {
    data class Valid(
        val openThreshold: Float,
        val closeThreshold: Float,
        val confirmMs: Long,
        val aiConfidencePercent: Int
    ) : GuardSettingsValidation

    data class Invalid(val errors: GuardSettingsErrors) : GuardSettingsValidation
}
