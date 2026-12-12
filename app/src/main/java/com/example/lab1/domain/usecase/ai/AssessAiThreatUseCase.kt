package com.example.lab1.domain.usecase.ai

import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.AiThreat
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.model.Prediction
import javax.inject.Inject

/**
 * False-alarm filter. The model was trained on light of 20-500 lux, so a jump to 11 lux looked like an opening
 * to it. A threat counts only if the window really had light above the opening threshold (set by the user),
 * and the model must be at least as sure as the user demands.
 */
class AssessAiThreatUseCase @Inject constructor() {

    operator fun invoke(prediction: Prediction, peakLux: Float, settings: GuardSettings): AiThreat {
        val accessClass = prediction.accessClass
        val threatClass = accessClass == AccessClass.OPENED || accessClass == AccessClass.TAMPERING
        val isThreat = threatClass && peakLux > settings.openThreshold
        val isConfident = prediction.confidence >= settings.aiConfidenceMin
        // an implausible threat is not passed to the AI rules of the scenarios either
        val usableClass = accessClass.takeIf { isConfident && (isThreat || !threatClass) }
        return AiThreat(isThreat, isConfident, usableClass)
    }
}
