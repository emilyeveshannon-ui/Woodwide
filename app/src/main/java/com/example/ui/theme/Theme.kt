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
    primary = MutedMossGreen,
    secondary = AgedPaper,
    tertiary = RedwoodTone,
    background = CharcoalDark,
    surface = CharcoalDark,
    onPrimary = CharcoalDark,
    onSecondary = CharcoalDark,
    onTertiary = White,
    onBackground = WarmParchment,
    onSurface = WarmParchment
)

private val LightColorScheme = lightColorScheme(
    primary = DeepForestGreen,
    secondary = MutedMossGreen,
    tertiary = RedwoodTone,
    background = WarmParchment,
    surface = AgedPaper,
    onPrimary = White,
    onSecondary = White,
    onTertiary = White,
    onBackground = CharcoalDark,
    onSurface = CharcoalDark
)

@Composable
fun WoodwideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamicColor false to enforce our carefully crafted custom editorial brand theme
    dynamicColor: Boolean = false,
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
