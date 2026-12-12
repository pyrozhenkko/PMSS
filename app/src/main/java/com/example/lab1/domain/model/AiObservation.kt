package com.example.lab1.domain.model

/** One model run: the prediction and the brightest raw sample of the window it looked at. */
data class AiObservation(val prediction: Prediction, val peakLux: Float)
