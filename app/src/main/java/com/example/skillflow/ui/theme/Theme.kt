package com.example.skillflow.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/** Full-screen phase colours: the phase must be clear from the floor, before the digits are read. */
object PhaseColors {
    val Prepare = Color(0xFFA94E00)
    val Work = Color(0xFF0B7A4B)
    val Rest = Color(0xFF1450B8)
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF1463E6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3EDFD),
    onPrimaryContainer = Color(0xFF1463E6),
    background = Color(0xFFF3F6FA),
    onBackground = Color(0xFF101C2B),
    surface = Color.White,
    onSurface = Color(0xFF101C2B),
    surfaceVariant = Color(0xFFE8EDF3),
    onSurfaceVariant = Color(0xFF5B6A7D),
    surfaceContainerHigh = Color.White,
    outline = Color(0xFFD5DDE6),
    outlineVariant = Color(0xFFDDE4EC)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5B9BFF),
    onPrimary = Color(0xFF07182F),
    primaryContainer = Color(0xFF1B3050),
    onPrimaryContainer = Color(0xFF9CC3FF),
    background = Color(0xFF0D151F),
    onBackground = Color(0xFFEAF0F7),
    surface = Color(0xFF17222F),
    onSurface = Color(0xFFEAF0F7),
    surfaceVariant = Color(0xFF213040),
    onSurfaceVariant = Color(0xFF93A3B6),
    surfaceContainerHigh = Color(0xFF1C2937),
    outline = Color(0xFF34465A),
    outlineVariant = Color(0xFF263444)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun SkillFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, shapes = AppShapes) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, content = content)
    }
}

/** White status bar icons while a coloured full-screen phase is shown. */
@Composable
fun LightSystemBarIcons() {
    val view = LocalView.current
    val dark = isSystemInDarkTheme()
    DisposableEffect(view, dark) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = !dark
            controller?.isAppearanceLightNavigationBars = !dark
        }
    }
}
