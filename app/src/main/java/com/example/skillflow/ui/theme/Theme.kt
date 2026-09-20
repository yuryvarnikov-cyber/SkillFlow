package com.example.skillflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val SkillBlue = Color(0xFF1677FF)
private val SkillBlueSoft = Color(0xFFEAF3FF)
private val AppBackground = Color(0xFFF6F8FC)
private val Ink = Color(0xFF0D1B2A)
private val Muted = Color(0xFF667085)
private val Line = Color(0xFFE6EAF0)

private val CleanColors = lightColorScheme(
    primary = SkillBlue,
    onPrimary = Color.White,
    primaryContainer = SkillBlueSoft,
    onPrimaryContainer = Ink,
    background = AppBackground,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF0F3F8),
    onSurfaceVariant = Muted,
    outline = Line
)

private val CleanShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp)
)

@Composable
fun SkillFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CleanColors,
        shapes = CleanShapes,
        content = content
    )
}
