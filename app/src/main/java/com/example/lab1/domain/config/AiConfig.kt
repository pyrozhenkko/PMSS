package com.example.lab1.domain.config

/** On-device AI parameters (the same values as in ml_training/train_model.py). */
object AiConfig {
    const val WINDOW = 20                        // samples in the window
    const val SAMPLE_PERIOD_MS = 100L            // 10 Hz -> 2 s window
    const val INFERENCE_PERIOD_MS = 500L         // prediction at most twice per second
    const val LUX_MAX = 1000f                    // upper bound of normalization
    const val ALERT_HOLD_MS = 3000L              // the AI alarm is held for another 3 s

    /** How long the AI alert of a closed opening can last: the window (2 s) + the hold (3 s). */
    const val MUTE_GRACE_MS = WINDOW * SAMPLE_PERIOD_MS + ALERT_HOLD_MS
}
