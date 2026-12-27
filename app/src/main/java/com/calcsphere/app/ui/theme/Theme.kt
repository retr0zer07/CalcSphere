package com.calcsphere.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val violet = Color(0xFF7251E5)
private val teal = Color(0xFF00897B)
private val orange = Color(0xFFE76F51)
private val blue = Color(0xFF2F6BFF)

private fun lightScheme(accent: Color) = lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.14f),
    onPrimaryContainer = accent,
    secondary = Color(0xFF5E6072),
    background = Color(0xFFF5F6FA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEEF0F6),
    onSurface = Color(0xFF1E1F29),
    onSurfaceVariant = Color(0xFF62647A),
    outline = Color(0xFFD1D3DF)
)

private fun darkScheme(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.25f),
    onPrimaryContainer = Color(0xFFE9E5FF),
    secondary = Color(0xFFCACBD8),
    tertiary = accent.copy(alpha = 0.75f),
    background = Color(0xFF111218),
    surface = Color(0xFF18191F),
    surfaceVariant = Color(0xFF282A34),
    onSurface = Color(0xFFF0F0F5),
    onSurfaceVariant = Color(0xFFB9BBC8),
    outline = Color(0xFF4B4D5A)
)

@Composable
fun CalcSphereTheme(
    darkTheme: Boolean,
    accentIndex: Int,
    content: @Composable () -> Unit
) {
    val accent = listOf(violet, teal, orange, blue)[accentIndex.coerceIn(0, 3)]
    val scheme: ColorScheme = if (darkTheme) darkScheme(accent) else lightScheme(accent)
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(),
        content = content
    )
}
