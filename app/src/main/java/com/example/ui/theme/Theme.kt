package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PetalRoseGoldNight,
    onPrimary = Color(0xFF4A1621),
    primaryContainer = PetalRoseDark,
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = PetalSageNight,
    onSecondary = Color(0xFF103627),
    secondaryContainer = Color(0xFF284638),
    onSecondaryContainer = Color(0xFFC7EBD8),
    tertiary = PetalGoldNight,
    onTertiary = Color(0xFF422C00),
    background = PetalBackgroundDark,
    onBackground = PetalOnSurfaceDark,
    surface = PetalSurfaceDark,
    onSurface = PetalOnSurfaceDark,
    surfaceVariant = PetalSurfaceVariantDark,
    onSurfaceVariant = PetalOnSurfaceVariantDark,
    outline = PetalOutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = PetalRose,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9DF),
    onPrimaryContainer = PetalRoseDark,
    secondary = PetalSage,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3EDE0),
    onSecondaryContainer = Color(0xFF072A1D),
    tertiary = PetalGold,
    onTertiary = Color.White,
    background = PetalBackgroundLight,
    onBackground = PetalOnSurfaceLight,
    surface = PetalSurfaceLight,
    onSurface = PetalOnSurfaceLight,
    surfaceVariant = PetalSurfaceVariantLight,
    onSurfaceVariant = PetalOnSurfaceVariantLight,
    outline = PetalOutlineLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our rich artisan palette by default
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
