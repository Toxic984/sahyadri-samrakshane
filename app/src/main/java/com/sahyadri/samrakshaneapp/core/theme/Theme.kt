package com.sahyadri.samrakshaneapp.core.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val ForestGreen = Color(0xFF2E7D32)
val EarthBrown = Color(0xFF8D6E63)
val LeafLight = Color(0xFFDCEFD7)
val Mist = Color(0xFFF7FBF4)
val CharcoalGreen = Color(0xFF102018)

private val LightScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = LeafLight,
    onPrimaryContainer = Color(0xFF073B16),
    secondary = EarthBrown,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEBDDD5),
    onSecondaryContainer = Color(0xFF3D261F),
    tertiary = Color(0xFF386A67),
    background = Mist,
    onBackground = Color(0xFF172018),
    surface = Color(0xFFFFFCF7),
    onSurface = Color(0xFF172018),
    surfaceVariant = Color(0xFFE1E7DC),
    onSurfaceVariant = Color(0xFF414A3F),
    outline = Color(0xFF70796D)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF9AD79B),
    onPrimary = Color(0xFF00390B),
    primaryContainer = Color(0xFF15531E),
    onPrimaryContainer = Color(0xFFB6F3B5),
    secondary = Color(0xFFD8C2B8),
    onSecondary = Color(0xFF3B2A24),
    secondaryContainer = Color(0xFF544039),
    onSecondaryContainer = Color(0xFFF5DED3),
    tertiary = Color(0xFFA0CFCC),
    background = CharcoalGreen,
    onBackground = Color(0xFFE3EADF),
    surface = Color(0xFF17251C),
    onSurface = Color(0xFFE3EADF),
    surfaceVariant = Color(0xFF3F4A3F),
    onSurfaceVariant = Color(0xFFC1C9BD),
    outline = Color(0xFF8B9588)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SahyadriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = if (darkTheme) DarkScheme else LightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = AppShapes,
        typography = MaterialTheme.typography,
        content = content
    )
}
