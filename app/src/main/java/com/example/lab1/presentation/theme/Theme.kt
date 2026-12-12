package com.example.lab1.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = SteelBlue40,
    onPrimary = Color.White,
    primaryContainer = SteelBlueContainerLight,
    onPrimaryContainer = Color(0xFF00243F),
    secondary = Slate40,
    tertiary = Amber40,
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    error = Danger40,
    errorContainer = DangerContainerLight,
    onErrorContainer = Color(0xFF410002)
)

private val DarkColors = darkColorScheme(
    primary = SteelBlue80,
    onPrimary = Color(0xFF00315A),
    primaryContainer = SteelBlueContainerDark,
    onPrimaryContainer = Color(0xFFD2E4F6),
    secondary = Slate80,
    tertiary = Amber80,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    error = Danger80,
    errorContainer = DangerContainerDark,
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun SafeBoxTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalExtraColors provides if (darkTheme) DarkExtraColors else LightExtraColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = SafeBoxTypography,
            content = content
        )
    }
}
