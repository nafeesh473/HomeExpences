package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HomeExpensesLightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = SageSecondary,
    onPrimaryContainer = ForestDeep,
    secondary = ForestPrimaryDark,
    onSecondary = Color.White,
    secondaryContainer = SageContainerStrong,
    onSecondaryContainer = ForestDeep,
    tertiary = InfoTeal,
    onTertiary = Color.White,
    tertiaryContainer = InfoContainer,
    onTertiaryContainer = Color(0xFF0A4742),
    background = CanvasBackground,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = CardSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFBF9),
    surfaceContainer = CardSurfaceVariant,
    surfaceContainerHigh = SageSecondary,
    surfaceContainerHighest = SageContainerStrong,
    outline = HairlineOutline,
    outlineVariant = SubtleOutline,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerContainer,
    onErrorContainer = Color(0xFF7A1F16)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HomeExpensesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HomeExpensesLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
