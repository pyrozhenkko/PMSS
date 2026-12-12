package com.example.lab1.domain.usecase.settings

import com.example.lab1.domain.config.GuardConfig
import com.example.lab1.domain.model.formatLux
import com.example.lab1.domain.validation.GuardSettingsErrors
import com.example.lab1.domain.validation.GuardSettingsInput
import com.example.lab1.domain.validation.GuardSettingsValidation
import com.example.lab1.domain.validation.InputResult
import com.example.lab1.domain.validation.NumberInput
import javax.inject.Inject

/**
 * Checks the numeric fields of the Settings form: every field against its own range, and the closing
 * threshold against the opening one (the hysteresis must exist, otherwise the safe state would flicker).
 */
class ValidateGuardSettingsUseCase @Inject constructor() {

    operator fun invoke(input: GuardSettingsInput): GuardSettingsValidation {
        val open = NumberInput.parseDecimal(
            input.openThreshold, GuardConfig.OPEN_THRESHOLD_MIN_LUX, GuardConfig.OPEN_THRESHOLD_MAX_LUX, UNIT_LUX
        )
        val maxClose = (open as? InputResult.Valid)?.value?.minus(GuardConfig.MIN_HYSTERESIS_LUX)
        val close = parseClose(input.closeThreshold, maxClose)
        val confirm = NumberInput.parseInteger(
            input.confirmMs, GuardConfig.OPEN_CONFIRM_MIN_MS, GuardConfig.OPEN_CONFIRM_MAX_MS, UNIT_MS
        )
        val confidence = NumberInput.parseInteger(
            input.aiConfidencePercent,
            GuardConfig.AI_CONFIDENCE_MIN_PERCENT.toLong(),
            GuardConfig.AI_CONFIDENCE_MAX_PERCENT.toLong(),
            UNIT_PERCENT
        )

        val errors = GuardSettingsErrors(
            openThreshold = (open as? InputResult.Invalid)?.message,
            closeThreshold = (close as? InputResult.Invalid)?.message,
            confirmMs = (confirm as? InputResult.Invalid)?.message,
            aiConfidencePercent = (confidence as? InputResult.Invalid)?.message
        )
        if (errors.hasErrors) return GuardSettingsValidation.Invalid(errors)
        return GuardSettingsValidation.Valid(
            openThreshold = (open as InputResult.Valid).value,
            closeThreshold = (close as InputResult.Valid).value,
            confirmMs = (confirm as InputResult.Valid).value,
            aiConfidencePercent = (confidence as InputResult.Valid).value.toInt()
        )
    }

    private fun parseClose(text: String, maxClose: Float?): InputResult<Float> {
        val parsed = NumberInput.parseDecimal(
            text, GuardConfig.CLOSE_THRESHOLD_MIN_LUX, GuardConfig.OPEN_THRESHOLD_MAX_LUX, UNIT_LUX
        )
        if (parsed !is InputResult.Valid || maxClose == null) return parsed
        return if (parsed.value > maxClose) {
            InputResult.Invalid("Must be below the opening threshold: at most ${maxClose.formatLux()} lux")
        } else {
            parsed
        }
    }

    private companion object {
        const val UNIT_LUX = "lux"
        const val UNIT_MS = "ms"
        const val UNIT_PERCENT = "%"
    }
}
