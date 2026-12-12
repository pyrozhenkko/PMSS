package com.example.lab1.domain.model

/** User-facing explanations of the current decision. */
object DecisionReason {
    const val CLOSED = "Safe closed"
    const val MANUAL = "Manual control has priority"
    const val AI_THREAT = "AI detected a threat - alarm"
    const val OPEN_MUTED = "Safe open, alarm reset"
    const val OPEN_DISARMED = "Safe open, guard disarmed"
}
