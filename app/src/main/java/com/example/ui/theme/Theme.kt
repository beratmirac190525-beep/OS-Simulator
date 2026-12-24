package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorOverlaySubtle = SlateBorder.copy(alpha = 0.55f)

private val TermOSDarkColorScheme = darkColorScheme(
    primary = TerminalCyan,
    onPrimary = VoidBlack,
    primaryContainer = SlateSurfaceHigh,
    onPrimaryContainer = TerminalCyan,
    secondary = TerminalEmerald,
    onSecondary = VoidBlack,
    secondaryContainer = SlateSurfaceElevated,
    onSecondaryContainer = TerminalEmerald,
    tertiary = TerminalAmber,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = ColorOverlaySubtle,
    error = TerminalRose,
    onError = VoidBlack,
)

val TermOSShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TermOSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TermOSDarkColorScheme,
        typography = TermOSTypography,
        shapes = TermOSShapes,
        content = content,
    )
}
