package com.example.lab1.presentation.scenarios

import com.example.lab1.domain.config.ScenarioConfig
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.validation.InputResult
import com.example.lab1.domain.validation.NumberInput

/** The rule the user is composing; the threshold stays text until the rule is added. */
data class ScenarioDraft(
    val condition: ScenarioCondition = ScenarioCondition.LUX_ABOVE,
    val thresholdText: String = ScenarioConfig.DEFAULT_THRESHOLD_TEXT,
    val aiClass: AccessClass = AccessClass.TAMPERING,
    val action: ScenarioAction = ScenarioAction.VIBRATION
) {
    /** The threshold as a number, or the reason why the text is not acceptable. */
    val threshold: InputResult<Float>
        get() = NumberInput.parseDecimal(
            thresholdText, ScenarioConfig.THRESHOLD_MIN_LUX, ScenarioConfig.THRESHOLD_MAX_LUX, "lux"
        )

    /** The message under the field; null when the field is fine or not used by the chosen condition. */
    val thresholdError: String?
        get() = if (condition == ScenarioCondition.AI_CLASS) null else (threshold as? InputResult.Invalid)?.message

    /** The "Add" button is enabled only for a rule that can be saved. */
    val isValid: Boolean get() = condition == ScenarioCondition.AI_CLASS || threshold is InputResult.Valid
}
