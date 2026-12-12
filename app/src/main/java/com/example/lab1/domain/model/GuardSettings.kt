package com.example.lab1.domain.model

import com.example.lab1.domain.config.GuardConfig

/**
 * The user settings of the main guard. The defaults are the values of Labs 4 and 6,
 * so until the user changes something the guard behaves exactly as before.
 */
data class GuardSettings(
    val openThreshold: Float = GuardConfig.OPEN_THRESHOLD_DEFAULT_LUX,       // lux
    val closeThreshold: Float = GuardConfig.CLOSE_THRESHOLD_DEFAULT_LUX,     // lux, hysteresis
    val confirmMs: Long = GuardConfig.OPEN_CONFIRM_DEFAULT_MS,               // opening debounce
    val aiConfidencePercent: Int = GuardConfig.AI_CONFIDENCE_DEFAULT_PERCENT,
    val aiAlarm: Boolean = true,        // the model (Lab 6) may raise the alarm
    val siren: Boolean = true,          // what the alarm switches on
    val flashlight: Boolean = true,
    val bleAlarm: Boolean = true
) {
    val aiConfidenceMin: Float get() = aiConfidencePercent / 100f

    /**
     * Brings any values (for example, damaged or written by an older version) back into the allowed ranges,
     * so the guard never works with a threshold that would break its logic.
     */
    fun sanitized(): GuardSettings {
        val open = openThreshold.takeIf { it.isFinite() }
            ?.coerceIn(GuardConfig.OPEN_THRESHOLD_MIN_LUX, GuardConfig.OPEN_THRESHOLD_MAX_LUX)
            ?: GuardConfig.OPEN_THRESHOLD_DEFAULT_LUX
        val maxClose = open - GuardConfig.MIN_HYSTERESIS_LUX
        val close = closeThreshold.takeIf { it.isFinite() }
            ?.coerceIn(GuardConfig.CLOSE_THRESHOLD_MIN_LUX, maxOf(GuardConfig.CLOSE_THRESHOLD_MIN_LUX, maxClose))
            ?: minOf(GuardConfig.CLOSE_THRESHOLD_DEFAULT_LUX, maxClose)
        return copy(
            openThreshold = open,
            closeThreshold = close,
            confirmMs = confirmMs.coerceIn(GuardConfig.OPEN_CONFIRM_MIN_MS, GuardConfig.OPEN_CONFIRM_MAX_MS),
            aiConfidencePercent = aiConfidencePercent
                .coerceIn(GuardConfig.AI_CONFIDENCE_MIN_PERCENT, GuardConfig.AI_CONFIDENCE_MAX_PERCENT)
        )
    }

    /** true - every numeric value is inside its range and the closing threshold is below the opening one. */
    val isValid: Boolean get() = this == sanitized()
}
