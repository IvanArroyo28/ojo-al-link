package io.github.ivanarroyo28.ojoallink.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    onSurfaceVariant = InkSoft,
    surfaceVariant = Mist,
)

private val DarkColors = darkColorScheme(
    primary = BlueLight,
    onPrimary = InkDeep,
    background = InkDeep,
    onBackground = Mist,
    surface = InkDeep,
    onSurface = Mist,
    onSurfaceVariant = Color(0xFFB4BEDF),
    surfaceVariant = MistDark,
)

// No usamos los colores dinámicos de Android 12: la app debe verse igual que la web.
@Composable
fun OjoAlLinkTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
