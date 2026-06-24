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
    primary = GoldAccent,
    secondary = BurgundyAccent,
    tertiary = GoldAccentLight,
    background = CinematicBackground,
    surface = CinematicSurface,
    surfaceVariant = CinematicSurfaceVariant,
    onPrimary = CinematicBackground,
    onSecondary = TextWhite,
    onTertiary = CinematicBackground,
    onBackground = TextWhite,
    onSurface = TextWhite,
    onSurfaceVariant = TextGrayLight,
    error = ErrorRed,
    onError = TextWhite
)

// Since Film Oracle is "dark-mode first", we enforce the Dark Color Scheme
// for that premium late-night cinema aesthetic.
private val LightColorScheme = DarkColorScheme

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark mode for premium cinematic experience
    dynamicColor: Boolean = false, // Disable dynamic colors to keep brand aesthetic consistent
    content: @Composable () -> Unit,
) {
    // We strictly use the cinematic DarkColorScheme to preserve brand identity
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
