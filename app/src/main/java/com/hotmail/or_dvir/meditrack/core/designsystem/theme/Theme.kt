package com.hotmail.or_dvir.meditrack.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.hotmail.or_dvir.meditrack.core.domain.ThemeMode

/**
 * Semantic status colors not included in Material 3's default [androidx.compose.material3.ColorScheme].
 */
@Immutable
data class MediTrackSemanticColors(
    val success: Color,
    val onSuccess: Color,
)

private val LightSemanticColors = MediTrackSemanticColors(
    success = Color(0xFF2E7D4F),
    onSuccess = Color(0xFFFFFFFF),
)

private val DarkSemanticColors = MediTrackSemanticColors(
    success = Color(0xFF66BB84),
    onSuccess = Color(0xFF00381C),
)

private val LocalMediTrackSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme()
private val DarkColorScheme = darkColorScheme()

object MediTrackTheme {
    val semanticColors: MediTrackSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMediTrackSemanticColors.current
}

/**
 * App-wide Material 3 theme using baseline Material 3 colors until final branding is chosen.
 */
@Composable
fun MediTrackTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (useDarkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalMediTrackSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}
