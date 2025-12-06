package com.example.piceapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF00695C),
    secondary = androidx.compose.ui.graphics.Color(0xFF00897B),
    tertiary = androidx.compose.ui.graphics.Color(0xFF26A69A)
)   

private val DarkColors = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF80CBC4),
    secondary = androidx.compose.ui.graphics.Color(0xFF4DB6AC),
    tertiary = androidx.compose.ui.graphics.Color(0xFF26A69A)
)

@Composable
fun PiceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
