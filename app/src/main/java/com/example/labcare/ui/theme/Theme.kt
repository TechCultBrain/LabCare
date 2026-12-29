package com.example.labcare.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

private val LightColorScheme = lightColorScheme(
    primary = LabCareBlue,
    onPrimary = LabCareWhite,
    primaryContainer = Color(0xFFD4E5FF),
    onPrimaryContainer = Color(0xFF001C38),
    secondary = LabCareTeal,
    onSecondary = LabCareWhite,
    secondaryContainer = Color(0xFFDDF3F2),
    onSecondaryContainer = Color(0xFF00201D),
    tertiary = Color(0xFF49617A),
    onTertiary = LabCareWhite,
    background = LabCareSurface,
    onBackground = LabCareOnSurface,
    surface = LabCareWhite,
    surfaceContainerLowest = LabCareWhite,
    surfaceContainerLow = Color(0xFFF1F5FB),
    surfaceContainer = Color(0xFFEBF1F8),
    surfaceContainerHigh = Color(0xFFE4ECF5),
    surfaceContainerHighest = Color(0xFFDDE7F2),
    surfaceVariant = Color(0xFFEAF0F7),
    surfaceTint = LabCareBlue,
    onSurface = LabCareOnSurface,
    onSurfaceVariant = LabCareOnSurfaceVariant,
    outline = LabCareOutline,
    outlineVariant = LabCareOutlineVariant,
    error = Color(0xFFBA1A1A),
    onError = LabCareWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9CCAFF),
    onPrimary = Color(0xFF00325B),
    primaryContainer = Color(0xFF00497F),
    onPrimaryContainer = Color(0xFFD4E5FF),
    secondary = Color(0xFF60DBCF),
    onSecondary = Color(0xFF003733),
    secondaryContainer = Color(0xFF005049),
    onSecondaryContainer = Color(0xFF7FF4E9),
    tertiary = Color(0xFFB2C9E3),
    onTertiary = Color(0xFF1C3349),
    background = LabCareDarkBackground,
    onBackground = LabCareDarkOnSurface,
    surface = LabCareDarkSurface,
    surfaceContainerLowest = Color(0xFF091220),
    surfaceContainerLow = Color(0xFF132135),
    surfaceContainer = Color(0xFF192A40),
    surfaceContainerHigh = Color(0xFF203249),
    surfaceContainerHighest = Color(0xFF293D55),
    surfaceVariant = Color(0xFF293D55),
    onSurface = LabCareDarkOnSurface,
    onSurfaceVariant = LabCareDarkOnSurfaceVariant,
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun LabCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontFamily: FontFamily = LabCareFontFamily,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = labCareTypography(fontFamily),
        content = content
    )
}
