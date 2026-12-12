package com.example.lab1.domain.config

/** Parameters of the user smart scenarios. */
object ScenarioConfig {
    const val CONFIRM_MS = 500L                  // a lux rule fires only if its condition holds this long
    const val HYSTERESIS_LUX = 2f                // a lux rule is released only 2 lux past its threshold
    const val VIBRATION_PULSE_MS = 150L          // the scenario vibration is a soft pulse, not the siren
    const val VIBRATION_PAUSE_MS = 850L
    const val DEFAULT_THRESHOLD_TEXT = "10"      // the example from the task: "if X > 10, vibrate"
    const val THRESHOLD_MIN_LUX = 0.1f
    const val THRESHOLD_MAX_LUX = 1000f
    const val MAX_RULES = 20                     // a sane limit, so the rule list and the evaluation stay cheap
}
