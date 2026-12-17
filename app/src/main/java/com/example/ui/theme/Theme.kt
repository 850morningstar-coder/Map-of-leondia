package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LeonidaDarkColorScheme = darkColorScheme(
    primary = ViceCoral,
    onPrimary = MidnightOcean,
    primaryContainer = ViceCoralContainer,
    onPrimaryContainer = OnViceCoralContainer,
    secondary = MiamiCyan,
    onSecondary = MidnightOcean,
    secondaryContainer = MiamiCyanContainer,
    onSecondaryContainer = OnMiamiCyanContainer,
    tertiary = SunsetGold,
    onTertiary = MidnightOcean,
    tertiaryContainer = SunsetGoldContainer,
    onTertiaryContainer = OnSunsetGoldContainer,
    background = MidnightOcean,
    onBackground = TextPrimary,
    surface = DeepObsidian,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = TextSecondary,
    outline = BorderGlow,
    outlineVariant = Color(0xFF1D2840)
)

private val LeonidaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LeonidaMapTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LeonidaDarkColorScheme,
        typography = LeonidaTypography,
        shapes = LeonidaShapes,
        content = content
    )
}
