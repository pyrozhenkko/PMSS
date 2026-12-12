package com.example.lab1.domain.engine

import com.example.lab1.domain.config.AiConfig
import com.example.lab1.domain.config.GuardConfig
import com.example.lab1.domain.model.Decision
import com.example.lab1.domain.model.DecisionReason
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.formatLux

/**
 * Decision-making logic block. Pure Kotlin without Android dependencies,
 * so it is checked with ordinary unit tests.
 */
class DecisionEngine(
    private var openThreshold: Float = GuardConfig.OPEN_THRESHOLD_DEFAULT_LUX,
    private var closeThreshold: Float = GuardConfig.CLOSE_THRESHOLD_DEFAULT_LUX,
    private var confirmMs: Long = GuardConfig.OPEN_CONFIRM_DEFAULT_MS,
    private val muteGraceMs: Long = AiConfig.MUTE_GRACE_MS
) {
    private var state = SafeState.CLOSED
    private var aboveSince: Long? = null    // since when lux has stayed above the threshold
    private var muted = false               // the user has reset the alarm
    private var mutedAt: Long? = null       // start of the grace period of the reset; null - not stamped yet

    /** true - the threshold is exceeded, but the confirmation time has not passed yet. */
    val isOpenPending: Boolean get() = state == SafeState.CLOSED && aboveSince != null

    /** The thresholds come from the user settings; the current state (OPEN / CLOSED) is kept. */
    fun configure(openThreshold: Float, closeThreshold: Float, confirmMs: Long) {
        this.openThreshold = openThreshold
        this.closeThreshold = closeThreshold
        this.confirmMs = confirmMs
    }

    /** "Reset alarm": silences the current alarm only; the next opening or threat raises it again. */
    fun acknowledge() {
        muted = true
        mutedAt = null
    }

    /**
     * manualAlarm / manualFlashlight: null - automation, otherwise a forced value.
     * mlAlert - the model (Lab 6) confidently recognized an opening or a tampering attempt.
     */
    fun evaluate(
        lux: Float, nowMs: Long, armed: Boolean,
        manualAlarm: Boolean? = null, manualFlashlight: Boolean? = null,
        mlAlert: Boolean = false
    ): Decision {
        when (state) {
            SafeState.CLOSED ->
                if (lux > openThreshold) {
                    // Debounce: a short flash is not treated as an opening
                    val since = aboveSince ?: nowMs.also { aboveSince = it }
                    if (nowMs - since >= confirmMs) {
                        state = SafeState.OPEN
                        aboveSince = null
                        muted = false       // a new opening is a new alarm, the old reset no longer applies
                    }
                } else {
                    aboveSince = null
                }
            // Hysteresis: back to CLOSED only below the closing threshold so the state does not "flicker"
            SafeState.OPEN -> if (lux < closeThreshold) {
                state = SafeState.CLOSED
                mutedAt = nowMs     // the grace period is counted from the moment of closing
            }
        }
        // After closing, the model still holds its alert for the opening that was just reset, so the reset
        // stays in force for a short grace period - otherwise the siren would come back for a few seconds.
        // It never lasts longer than that, so a real threat after the reset is not suppressed.
        if (muted && state == SafeState.CLOSED) {
            val since = mutedAt ?: nowMs.also { mutedAt = it }
            if (!mlAlert || nowMs - since >= muteGraceMs) muted = false
        }
        // ML complements the threshold: flickering (tampering) does not pass the debounce, but the model sees it
        val autoAlarm = armed && !muted && (state == SafeState.OPEN || mlAlert)
        val reason = when {
            manualAlarm != null || manualFlashlight != null -> DecisionReason.MANUAL
            autoAlarm && state == SafeState.CLOSED -> DecisionReason.AI_THREAT
            autoAlarm -> "lux > ${openThreshold.formatLux()} and guard armed - alarm"
            state == SafeState.OPEN && muted -> DecisionReason.OPEN_MUTED
            state == SafeState.OPEN -> DecisionReason.OPEN_DISARMED
            else -> DecisionReason.CLOSED
        }
        // Manual control has priority over automation
        return Decision(state, manualAlarm ?: autoAlarm, manualFlashlight ?: autoAlarm, reason, autoAlarm)
    }
}
