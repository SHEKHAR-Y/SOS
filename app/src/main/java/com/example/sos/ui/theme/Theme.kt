package com.example.sos.ui.theme

import android.app.Activity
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

    primary = TechCyan,
    onPrimary = Color.Black,

    secondary = TechCyanLight,
    onSecondary = Color.Black,

    tertiary = CalmSuccess,
    onTertiary = Color.White,

    background = TechDarkBackground,
    onBackground = DarkTextPrimary,

    surface = TechDarkSurface,
    onSurface = DarkTextPrimary,

    surfaceVariant = TechDarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,

    error = CalmDanger,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(

    primary = TechCyan,
    onPrimary = Color.White,

    secondary = TechCyanLight,
    onSecondary = Color.Black,

    tertiary = CalmSuccess,
    onTertiary = Color.White,

    background = TechLightBackground,
    onBackground = LightTextPrimary,

    surface = TechLightSurface,
    onSurface = LightTextPrimary,

    surfaceVariant = Color(0xFFE8E8E8),
    onSurfaceVariant = LightTextSecondary,

    error = CalmDanger,
    onError = Color.White

)


@Composable
fun SOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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