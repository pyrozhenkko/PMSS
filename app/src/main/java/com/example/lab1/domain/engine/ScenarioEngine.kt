package com.example.lab1.domain.engine

import com.example.lab1.domain.config.AiConfig
import com.example.lab1.domain.config.ScenarioConfig
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioResult
import com.example.lab1.domain.model.ScenarioRule
import kotlin.math.min

/**
 * Evaluates the user rules. Pure Kotlin, like DecisionEngine, so it is covered by JVM unit tests.
 * Noise suppression: a lux rule fires only after its condition has held for 500 ms (debounce)
 * and is released only 2 lux past the threshold (hysteresis), so the sensor noise around
 * the threshold does not switch the action on and off. An AI rule is released only after the
 * class has been absent for 3 s, because the model can label one window as FLICKER between flashes.
 */
class ScenarioEngine(
    private val confirmMs: Long = ScenarioConfig.CONFIRM_MS,
    private val hysteresis: Float = ScenarioConfig.HYSTERESIS_LUX,
    private val aiHoldMs: Long = AiConfig.ALERT_HOLD_MS
) {
    private val active = mutableSetOf<Long>()          // ids of the fired rules
    private val since = mutableMapOf<Long, Long>()     // lux condition holds since
    private val lastSeen = mutableMapOf<Long, Long>()  // AI class was seen last

    /** aiClass - the class the model reported with enough confidence, null - no confident prediction. */
    fun evaluate(rules: List<ScenarioRule>, lux: Float, aiClass: AccessClass?, nowMs: Long): ScenarioResult {
        val enabled = rules.filter { it.enabled }
        val ids = enabled.map { it.id }.toSet()
        // a deleted or disabled rule releases its action at once
        active.retainAll(ids)
        since.keys.retainAll(ids)
        lastSeen.keys.retainAll(ids)

        val fired = mutableListOf<ScenarioRule>()
        for (rule in enabled) {
            val holds = holds(rule, lux, aiClass)
            if (rule.id in active) {
                if (isReleased(rule, lux, holds, nowMs)) active.remove(rule.id)
            } else if (holds && isConfirmed(rule, nowMs)) {
                active += rule.id
                fired += rule
            } else if (!holds) {
                since.remove(rule.id)
            }
            if (holds && rule.condition == ScenarioCondition.AI_CLASS) lastSeen[rule.id] = nowMs
        }
        val activeRules = enabled.filter { it.id in active }
        return ScenarioResult(activeRules.map { it.action }.toSet(), activeRules, fired, since.isNotEmpty())
    }

    private fun holds(rule: ScenarioRule, lux: Float, aiClass: AccessClass?) = when (rule.condition) {
        ScenarioCondition.LUX_ABOVE -> lux > rule.threshold
        ScenarioCondition.LUX_BELOW -> lux < rule.threshold
        ScenarioCondition.AI_CLASS -> aiClass == rule.aiClass
    }

    /** The model already looks at a 2 s window: only lux conditions need debounce. */
    private fun isConfirmed(rule: ScenarioRule, nowMs: Long): Boolean {
        if (rule.condition == ScenarioCondition.AI_CLASS) return true
        val start = since.getOrPut(rule.id) { nowMs }
        if (nowMs - start < confirmMs) return false
        since.remove(rule.id)
        return true
    }

    private fun isReleased(rule: ScenarioRule, lux: Float, holds: Boolean, nowMs: Long) = when (rule.condition) {
        // the band is at most half of the threshold, so "lux > 1" can be released
        ScenarioCondition.LUX_ABOVE -> lux < rule.threshold - min(hysteresis, rule.threshold / 2)
        ScenarioCondition.LUX_BELOW -> lux > rule.threshold + hysteresis
        ScenarioCondition.AI_CLASS -> !holds && nowMs - (lastSeen[rule.id] ?: 0L) >= aiHoldMs
    }
}
