package com.example.lab1.domain.validation

/** The texts of the numeric fields of the Settings screen. */
data class GuardSettingsInput(
    val openThreshold: String,
    val closeThreshold: String,
    val confirmMs: String,
    val aiConfidencePercent: String
)
