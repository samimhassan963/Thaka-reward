package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldPrimary,
    onSecondary = EmeraldDeep,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldDeep,
    tertiary = EmeraldMid,
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSoft,
    outlineVariant = Color(0xFFE3EBE6),
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkAccent,
    onPrimary = EmeraldDeep,
    primaryContainer = Color(0xFF144235),
    onPrimaryContainer = EmeraldSoft,
    secondary = GoldBright,
    onSecondary = EmeraldDeep,
    secondaryContainer = Color(0xFF42320C),
    onSecondaryContainer = GoldContainer,
    tertiary = EmeraldMid,
    onTertiary = Color.White,
    background = ForestBackground,
    onBackground = TextOnDark,
    surface = ForestSurface,
    onSurface = TextOnDark,
    surfaceVariant = ForestSurfaceHigh,
    onSurfaceVariant = TextOnDarkMuted,
    outline = ForestOutline,
    outlineVariant = Color(0xFF1E3B31),
    error = Color(0xFFFF8F8F),
    onError = Color(0xFF4A0D0D),
    errorContainer = Color(0xFF5F1818),
    onErrorContainer = Color(0xFFFFD6D6)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TakaRewardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
