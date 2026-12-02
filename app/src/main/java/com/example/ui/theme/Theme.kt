package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StudioDarkColorScheme = darkColorScheme(
    primary = TungstenGold,
    onPrimary = TungstenGoldDark,
    primaryContainer = Color(0xFF3A2D12),
    onPrimaryContainer = TungstenGold,
    secondary = CoralRose,
    onSecondary = Color.White,
    secondaryContainer = CoralRoseContainer,
    onSecondaryContainer = Color(0xFFFFD9DF),
    tertiary = MintReady,
    onTertiary = Color(0xFF003826),
    background = StudioObsidian,
    onBackground = PaperWhite,
    surface = StudioSurface,
    onSurface = PaperWhite,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = MutedSilver,
    surfaceContainerHigh = StudioSurfaceHigh,
    surfaceContainerHighest = StudioSurfaceHighest,
    outline = StudioOutline,
    error = ErrorCrimson,
    onError = Color(0xFF3B0808)
)

private val StudioLightColorScheme = lightColorScheme(
    primary = DaylightAmber,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE7C2),
    onPrimaryContainer = Color(0xFF422700),
    secondary = DaylightRose,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD9E0),
    onSecondaryContainer = Color(0xFF4A0A1B),
    tertiary = Color(0xFF007E5B),
    onTertiary = Color.White,
    background = DaylightCanvas,
    onBackground = DaylightInk,
    surface = DaylightSurface,
    onSurface = DaylightInk,
    surfaceVariant = DaylightSurfaceHigh,
    onSurfaceVariant = Color(0xFF5A566B),
    outline = Color(0xFFD5CFC7),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PhotoboothProTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PhotoboothTypography,
        shapes = StudioShapes,
        content = content
    )
}
