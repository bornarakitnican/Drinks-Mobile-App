package com.example.piceapp.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF00695C),       // Teal (za sokove)
    onPrimary = Color.White,
    primaryContainer = Color(0xFF26A69A),
    onPrimaryContainer = Color(0xFF00332C),

    secondary = Color(0xFF0061A4),     // Plava (za Piva)
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF42A5F5),
    onSecondaryContainer = Color(0xFF001D36),

    tertiary = Color(0xFF8E24AA),      // Ljubičasta (za Vina)
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBA68C8),
    onTertiaryContainer = Color(0xFF370042),

    error = Color(0xFFD32F2F),
    onError = Color.White,
    errorContainer = Color(0xFFE57373),         //Crvena(Za alkoholna)
    onErrorContainer = Color.White,
)