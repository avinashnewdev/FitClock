package com.avinash.fitclock.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

private val WarmBackground = Color(0xFFECEBE7)
private val WarmSurface = Color(0xFFF7F6F3)
private val Ink = Color(0xFF151515)
private val Muted = Color(0xFF8A8880)
private val Orange = Color(0xFFF2601F)
private val Track = Color(0xFFDCDBD6)

private val LightColors = lightColorScheme(
    primary = Orange,
    onPrimary = Color.White,
    secondary = Muted,
    background = WarmBackground,
    onBackground = Ink,
    surface = WarmSurface,
    onSurface = Ink,
    surfaceVariant = Track,
    onSurfaceVariant = Muted,
    outline = Color(0x1F151515),
    error = Orange
)

private val DarkColors = darkColorScheme(
    primary = Orange,
    onPrimary = Color.White,
    secondary = Color(0xFF7D7C77),
    background = Color(0xFF121211),
    onBackground = Color(0xFFF3F2EE),
    surface = Color(0xFF1C1C1B),
    onSurface = Color(0xFFF3F2EE),
    surfaceVariant = Color(0xFF34342F),
    onSurfaceVariant = Color(0xFFB0AEA6),
    outline = Color(0x2EFFFFFF),
    error = Orange
)

@Composable
fun FitClockTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val base = Typography()
    val type = Typography(
        headlineLarge = base.headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Light),
        titleLarge = base.titleLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold),
        bodyLarge = base.bodyLarge.copy(fontFamily = FontFamily.SansSerif),
        bodyMedium = base.bodyMedium.copy(fontFamily = FontFamily.SansSerif),
        labelMedium = base.labelMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium)
    )
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = type,
        content = content
    )
}
