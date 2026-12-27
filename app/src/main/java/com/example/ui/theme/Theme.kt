package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StarFireDarkColorScheme = darkColorScheme(
    primary = StarFireGold,
    onPrimary = StarFireOnGold,
    primaryContainer = Color(0xFF4A2E00),
    onPrimaryContainer = Color(0xFFFFE57F),
    secondary = StarFireViolet,
    onSecondary = Color.White,
    secondaryContainer = StarFireSurfaceVariant,
    onSecondaryContainer = Color(0xFFEADFFF),
    tertiary = StarFireCoral,
    onTertiary = Color.White,
    background = StarFireBg,
    onBackground = StarFireTextPrimary,
    surface = StarFireSurface,
    onSurface = StarFireTextPrimary,
    surfaceVariant = StarFireSurfaceVariant,
    onSurfaceVariant = StarFireTextSecondary,
    surfaceContainerLowest = Color(0xFF0A051A),
    surfaceContainerLow = StarFireBgElevated,
    surfaceContainer = StarFireSurface,
    surfaceContainerHigh = StarFireSurfaceVariant,
    surfaceContainerHighest = StarFireSurfaceBright,
    outline = StarFireOutline,
    outlineVariant = StarFireDivider,
    error = StarFireError,
    onError = Color.White,
)

val StarFireShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun ASStarFireTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StarFireDarkColorScheme,
        typography = StarFireTypography,
        shapes = StarFireShapes,
        content = content
    )
}
