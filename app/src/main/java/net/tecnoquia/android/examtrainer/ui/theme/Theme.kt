package net.tecnoquia.android.examtrainer.ui.theme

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
    primary = OrangeLight,
    onPrimary = Color(0xFF3E2000),
    primaryContainer = Color(0xFF6D3B00),
    onPrimaryContainer = OrangeLight,
    secondary = OrangePrimary,
    onSecondary = Color(0xFF2A1700),
    secondaryContainer = Color(0xFF5C3500),
    onSecondaryContainer = Color(0xFFFFDDB8),
    tertiary = OrangeDark,
    onTertiary = Color(0xFF2A1700),
    background = Color(0xFF1F1B16),
    onBackground = Color(0xFFEAE1D8),
    surface = Color(0xFF1F1B16),
    onSurface = Color(0xFFEAE1D8),
    surfaceVariant = Color(0xFF51443A),
    onSurfaceVariant = Color(0xFFD6C4B5)
)

private val LightColorScheme = lightColorScheme(
    primary = OrangeText,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = OrangeLight,
    onPrimaryContainer = OrangeText,
    secondary = OrangePrimary,
    onSecondary = Color(0xFF2A1700),
    secondaryContainer = Color(0xFFFFEAD5),
    onSecondaryContainer = OrangeText,
    tertiary = OrangeDark,
    onTertiary = Color(0xFF2A1700),
    background = WarmBackground,
    onBackground = Color(0xFF1F1B16),
    surface = WarmBackground,
    onSurface = Color(0xFF1F1B16),
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WarmOnSurfaceVariant
)

@Composable
fun ExamTrainerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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