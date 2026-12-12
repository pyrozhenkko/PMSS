package com.example.lab1.domain.model

/** What a smart scenario watches. */
enum class ScenarioCondition(val title: String) {
    LUX_ABOVE("lux >"),
    LUX_BELOW("lux <"),
    AI_CLASS("AI =")
}
