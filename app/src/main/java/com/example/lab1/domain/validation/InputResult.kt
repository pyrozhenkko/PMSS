package com.example.lab1.domain.validation

/** The result of parsing a user input: a value or a message for the user. */
sealed interface InputResult<out T> {
    data class Valid<T>(val value: T) : InputResult<T>
    data class Invalid(val message: String) : InputResult<Nothing>
}
