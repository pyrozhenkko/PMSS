package com.example.lab1.domain.model

/** A user smart scenario: "IF <condition> THEN <action>", for example "IF lux > 10 THEN vibration". */
data class ScenarioRule(
    val id: Long = 0,
    val condition: ScenarioCondition,        // LUX_ABOVE | LUX_BELOW | AI_CLASS
    val threshold: Float = 0f,               // lux; used by LUX_ABOVE / LUX_BELOW
    val aiClass: AccessClass = AccessClass.TAMPERING,   // used by AI_CLASS
    val action: ScenarioAction,              // VIBRATION | FLASHLIGHT | BLE_ALARM | CLOUD_EVENT
    val enabled: Boolean = true
) {
    /** Human-readable form of a rule for the UI, Logcat and the cloud log. */
    fun describe(): String {
        val subject = when (condition) {
            ScenarioCondition.AI_CLASS -> "${condition.title} ${aiClass.name}"
            else -> "${condition.title} ${threshold.formatLux()}"
        }
        return "IF $subject THEN ${action.title}"
    }

    /** The same condition and action - such a rule is not added twice. The unused field is ignored. */
    fun isSameAs(other: ScenarioRule): Boolean =
        condition == other.condition && action == other.action &&
            if (condition == ScenarioCondition.AI_CLASS) aiClass == other.aiClass else threshold == other.threshold
}
