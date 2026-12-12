package com.example.lab1.presentation.mvi

import com.example.lab1.R
import com.example.lab1.domain.error.DomainException

/**
 * Business errors are shown as they are, everything else (JSON that did not parse, I/O, SQLite, a bug)
 * is only "Something went wrong"; the original stack trace goes to Logcat, never to the screen.
 */
fun Throwable.toUiText(): UiText {
    val businessMessage = (this as? DomainException)?.message
    return if (!businessMessage.isNullOrBlank()) UiText.Plain(businessMessage) else UiText.of(R.string.error_generic)
}
