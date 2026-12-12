package com.example.lab1.domain.error

/**
 * A business error: its message is written for the user and may be shown as it is.
 * Every other Throwable is technical: the UI shows only "Something went wrong", Logcat gets the stack trace.
 */
class DomainException(message: String, cause: Throwable? = null) : Exception(message, cause)
