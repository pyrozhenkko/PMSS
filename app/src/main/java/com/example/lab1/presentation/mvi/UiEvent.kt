package com.example.lab1.presentation.mvi

/** One-shot effects from a ViewModel to its screen: they are delivered exactly once, even after a rotation. */
sealed interface UiEvent {
    /** An ordinary notification (a rule was added, the network is gone). */
    data class Message(val text: UiText) : UiEvent

    /** An error. Technical errors arrive here as the generic "Something went wrong". */
    data class Error(val text: UiText) : UiEvent
}
