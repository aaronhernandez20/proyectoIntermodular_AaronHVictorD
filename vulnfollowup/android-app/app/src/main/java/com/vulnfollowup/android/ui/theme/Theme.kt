package com.vulnfollowup.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Navy,
    secondary = Secondary,
    onSecondary = Color.White,
    error = Danger,
    onError = Color.White,
    background = Background,
    onBackground = TextDark,
    surface = SurfaceLight,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Medium,
    outline = Outline,
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Navy,
    primaryContainer = PrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF5EEAD4),
    error = Color(0xFFFCA5A5),
    background = DarkBackground,
    onBackground = Color(0xFFF1F5F9),
    surface = DarkSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569),
)

// Sin colores dinámicos de Android 12: la app usa siempre los colores de la marca,
// igual que la web. Sigue el modo claro/oscuro del sistema.
@Composable
fun VulnFollowUpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
