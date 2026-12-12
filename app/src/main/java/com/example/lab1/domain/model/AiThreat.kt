package com.example.lab1.domain.model

/** How the guard treats a prediction after the plausibility and confidence checks. */
data class AiThreat(
    val isThreat: Boolean,                 // opening / tampering that is really plausible
    val isConfident: Boolean,
    val confidentClass: AccessClass?       // the class for the AI rules of the scenarios, null - not usable
) {
    /** The model may raise the alarm only for a plausible threat it is sure about. */
    val raisesAlarm: Boolean get() = isThreat && isConfident
}
