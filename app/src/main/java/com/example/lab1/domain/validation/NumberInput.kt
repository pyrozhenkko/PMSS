package com.example.lab1.domain.validation

import com.example.lab1.domain.config.GuardConfig
import com.example.lab1.domain.model.formatLux

/**
 * Parsing and filtering of numbers typed by the user. The text field first removes everything that is not
 * a digit or a separator ([filterDecimal], [filterInteger]); the parser still checks the result, because
 * a value can also come from a paste, a restored state or a damaged file.
 * "NaN", "Infinity", "1e9", "-5", "+5", "0x10" or an empty string never become a number.
 */
object NumberInput {
    private val DECIMAL = Regex("""\d{1,6}([.,]\d{1,2})?""")
    private val INTEGER = Regex("""\d{1,9}""")

    fun parseDecimal(text: String, min: Float, max: Float, unit: String): InputResult<Float> {
        val value = text.trim()
        if (value.isEmpty()) return InputResult.Invalid("Enter a value")
        if (!DECIMAL.matches(value)) return InputResult.Invalid("Use digits only, for example 12.5")
        val number = value.replace(',', '.').toFloat()
        if (number < min || number > max) {
            return InputResult.Invalid("Allowed range: ${min.formatLux()} to ${max.formatLux()} $unit")
        }
        return InputResult.Valid(number)
    }

    fun parseInteger(text: String, min: Long, max: Long, unit: String): InputResult<Long> {
        val value = text.trim()
        if (value.isEmpty()) return InputResult.Invalid("Enter a value")
        if (!INTEGER.matches(value)) return InputResult.Invalid("Use digits only, for example 500")
        val number = value.toLong()
        if (number < min || number > max) return InputResult.Invalid("Allowed range: $min to $max $unit")
        return InputResult.Valid(number)
    }

    /** Keeps the digits and the first separator (a comma becomes a dot); everything else is dropped. */
    fun filterDecimal(raw: String, maxLength: Int = GuardConfig.INPUT_MAX_LENGTH): String {
        val result = StringBuilder()
        var hasSeparator = false
        for (char in raw) {
            if (result.length >= maxLength) break
            when {
                char in '0'..'9' -> result.append(char)
                (char == '.' || char == ',') && !hasSeparator -> {
                    hasSeparator = true
                    result.append('.')
                }
            }
        }
        return result.toString()
    }

    /** Keeps the digits only. */
    fun filterInteger(raw: String, maxLength: Int = GuardConfig.INPUT_MAX_LENGTH): String =
        raw.filter { it in '0'..'9' }.take(maxLength)
}
