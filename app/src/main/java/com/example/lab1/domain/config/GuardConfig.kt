package com.example.lab1.domain.config

/** Defaults and allowed ranges of the guard parameters the user can change on the Settings screen. */
object GuardConfig {
    const val OPEN_THRESHOLD_DEFAULT_LUX = 15f
    const val CLOSE_THRESHOLD_DEFAULT_LUX = 10f          // hysteresis: closes below 10 lux

    const val OPEN_THRESHOLD_MIN_LUX = 1f
    const val OPEN_THRESHOLD_MAX_LUX = 1000f
    const val CLOSE_THRESHOLD_MIN_LUX = 0.5f

    /** The closing threshold must stay at least this far below the opening one, or the hysteresis is gone. */
    const val MIN_HYSTERESIS_LUX = 0.5f

    const val OPEN_CONFIRM_DEFAULT_MS = 500L             // opening debounce
    const val OPEN_CONFIRM_MIN_MS = 100L
    const val OPEN_CONFIRM_MAX_MS = 10_000L

    const val AI_CONFIDENCE_DEFAULT_PERCENT = 70         // minimum model confidence to raise an alarm
    const val AI_CONFIDENCE_MIN_PERCENT = 50
    const val AI_CONFIDENCE_MAX_PERCENT = 99

    /** A text field never takes more characters than this, so a pasted novel cannot reach the parser. */
    const val INPUT_MAX_LENGTH = 7
}
