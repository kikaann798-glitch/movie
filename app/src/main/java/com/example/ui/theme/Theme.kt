package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CineRed,
    secondary = RadiantAmber,
    tertiary = GoldStar,
    background = MidnightObsidian,
    surface = CharcoalDark,
    onPrimary = TextHighContrast,
    onSecondary = MidnightObsidian,
    onTertiary = MidnightObsidian,
    onBackground = TextHighContrast,
    onSurface = TextHighContrast,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = TextMediumContrast,
    outline = BorderSlate
)

private val LightColorScheme = darkColorScheme(
    primary = CineRed,
    secondary = RadiantAmber,
    tertiary = GoldStar,
    background = MidnightObsidian,
    surface = CharcoalDark,
    onPrimary = TextHighContrast,
    onSecondary = MidnightObsidian,
    onTertiary = MidnightObsidian,
    onBackground = TextHighContrast,
    onSurface = TextHighContrast,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = TextMediumContrast,
    outline = BorderSlate
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force movie-theater dark theme experience
    dynamicColor: Boolean = false, // Disable dynamic colors to keep intentional Cinema styling
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
