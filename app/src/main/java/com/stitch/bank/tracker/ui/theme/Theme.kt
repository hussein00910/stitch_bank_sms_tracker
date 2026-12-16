package com.stitch.bank.tracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.stitch.bank.tracker.util.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF123B5D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E9F4),
    onPrimaryContainer = Color(0xFF092A43),
    secondary = Color(0xFF16845B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6F2E4),
    onSecondaryContainer = Color(0xFF064D34),
    tertiary = Color(0xFFB77A36),
    error = Color(0xFFC44F4A),
    background = Color(0xFFF3F6F8),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE9EFF3),
    outline = Color(0xFFCBD5DC),
    outlineVariant = Color(0xFFE0E7EC),
    onBackground = Color(0xFF172630),
    onSurface = Color(0xFF172630),
    onSurfaceVariant = Color(0xFF687984)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9AC5E3),
    onPrimary = Color(0xFF092A43),
    primaryContainer = Color(0xFF234B68),
    onPrimaryContainer = Color(0xFFD8E9F4),
    secondary = Color(0xFF70D4A9),
    onSecondary = Color(0xFF003923),
    secondaryContainer = Color(0xFF07583A),
    onSecondaryContainer = Color(0xFFD6F2E4),
    tertiary = Color(0xFFE5B77F),
    error = Color(0xFFFF938B),
    background = Color(0xFF10191F),
    surface = Color(0xFF18242C),
    surfaceVariant = Color(0xFF25343D),
    outline = Color(0xFF53636D),
    outlineVariant = Color(0xFF34434C),
    onBackground = Color(0xFFE5EDF1),
    onSurface = Color(0xFFE5EDF1),
    onSurfaceVariant = Color(0xFFADBBC3)
)

@Composable
fun BankTrackerTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}

/** Two-stop gradient derived from the current primary color, used for hero/balance cards. */
@Composable
fun primaryGradient(): List<Color> {
    val primary = MaterialTheme.colorScheme.primary
    return listOf(primary, lerp(primary, Color(0xFF16845B), 0.28f))
}
