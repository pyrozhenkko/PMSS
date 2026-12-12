package com.example.lab1.domain.model

/** Classes the model distinguishes (the order matches labels.txt). */
enum class AccessClass(val title: String) {
    CLOSED("Safe closed"),
    FLICKER("Accidental flash"),
    OPENED("Safe opening"),
    TAMPERING("Tampering attempt")
}
