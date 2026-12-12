package com.example.lab1.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** The semantic colors Material 3 has no slot for: "all is well", "pay attention" and the BLE terminal. */
@Immutable
data class ExtraColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val terminalBackground: Color,
    val terminalText: Color
)

val LightExtraColors = ExtraColors(
    success = Color(0xFF2E7D32),
    successContainer = Color(0xFFDDF0DE),
    warning = Color(0xFF9A5B00),
    warningContainer = Color(0xFFFFEFD1),
    terminalBackground = Color(0xFF101418),
    terminalText = Color(0xFF7CFC9A)
)

val DarkExtraColors = ExtraColors(
    success = Color(0xFF7BD17F),
    successContainer = Color(0xFF17381A),
    warning = Color(0xFFFFC76B),
    warningContainer = Color(0xFF45300A),
    terminalBackground = Color(0xFF0A0E11),
    terminalText = Color(0xFF7CFC9A)
)

val LocalExtraColors = staticCompositionLocalOf { LightExtraColors }

val MaterialTheme.extraColors: ExtraColors
    @Composable get() = LocalExtraColors.current
