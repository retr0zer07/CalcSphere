package com.calcsphere.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private data class Palette(
    val primary: Color,
    val operator: Color,
    val background: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val surfaceVariant: Color
)

private val palettes = listOf(
    Palette(Color(0xFF7656D8), Color(0xFFB4A0E8), Color(0xFFF2EEFA), Color(0xFFE3D9F4), Color(0xFF3E2A70), Color(0xFFECE8F3)),
    Palette(Color(0xFF2F6FD6), Color(0xFF9CBDE5), Color(0xFFEEF4FB), Color(0xFFD7E6F7), Color(0xFF173E73), Color(0xFFE3EBF5)),
    Palette(Color(0xFF27775A), Color(0xFF9FC4AA), Color(0xFFEDF3EE), Color(0xFFD7E7DA), Color(0xFF1E553F), Color(0xFFE0EBE2)),
    Palette(Color(0xFFD86A47), Color(0xFFC8BD9F), Color(0xFFF1EFE7), Color(0xFFE8DCCF), Color(0xFF633523), Color(0xFFE7E3D7))
)

private fun lightScheme(palette: Palette) = lightColorScheme(
    primary = palette.primary,
    onPrimary = Color.White,
    primaryContainer = palette.primaryContainer,
    onPrimaryContainer = palette.onPrimaryContainer,
    secondary = palette.operator,
    onSecondary = palette.onPrimaryContainer,
    background = palette.background,
    surface = Color(0xFFF9F8FC),
    surfaceVariant = palette.surfaceVariant,
    onSurface = Color(0xFF211D2A),
    onSurfaceVariant = Color(0xFF716C7B),
    outline = Color(0xFFDCD6E4)
)

private fun darkScheme(palette: Palette) = darkColorScheme(
    primary = palette.primary,
    onPrimary = Color.White,
    primaryContainer = palette.primary.copy(alpha = 0.28f),
    onPrimaryContainer = Color(0xFFF0EBFF),
    secondary = palette.operator,
    background = Color(0xFF15131A),
    surface = Color(0xFF1E1B25),
    surfaceVariant = Color(0xFF2B2635),
    onSurface = Color(0xFFF3F0F7),
    onSurfaceVariant = Color(0xFFBAB3C3),
    outline = Color(0xFF494153)
)

@Composable
fun CalcSphereTheme(
    darkTheme: Boolean,
    accentIndex: Int,
    content: @Composable () -> Unit
) {
    val palette = palettes[accentIndex.coerceIn(0, palettes.lastIndex)]
    val scheme: ColorScheme = if (darkTheme) darkScheme(palette) else lightScheme(palette)
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(),
        content = content
    )
}
