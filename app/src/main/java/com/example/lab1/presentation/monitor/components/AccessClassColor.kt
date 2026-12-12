package com.example.lab1.presentation.monitor.components

import androidx.compose.ui.graphics.Color
import com.example.lab1.domain.model.AccessClass

/** The colour of a model class on the AI card: green is calm, red is an opening, purple is tampering. */
fun AccessClass.color(): Color = when (this) {
    AccessClass.CLOSED -> Color(0xFF2E7D32)
    AccessClass.FLICKER -> Color(0xFFF9A825)
    AccessClass.OPENED -> Color(0xFFD32F2F)
    AccessClass.TAMPERING -> Color(0xFF8E24AA)
}
