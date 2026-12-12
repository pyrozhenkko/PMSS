package com.example.lab1.domain.validation

/** A message under every field that did not pass the check; null - the field is fine. */
data class GuardSettingsErrors(
    val openThreshold: String? = null,
    val closeThreshold: String? = null,
    val confirmMs: String? = null,
    val aiConfidencePercent: String? = null
) {
    val hasErrors: Boolean
        get() = openThreshold != null || closeThreshold != null || confirmMs != null || aiConfidencePercent != null
}
