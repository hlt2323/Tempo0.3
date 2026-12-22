package com.tempo.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Canvas = Color(0xFFF5F6F2)
val Ink = Color(0xFF24291E)
val Lime = Color(0xFFD2F865)
val TextMain = Color(0xFF1A1D15)
val Muted = Color(0xFF7A7F73)
val Soft = Color(0xFFECEEE8)

private val TempoColors = lightColorScheme(
    primary = Lime, onPrimary = Ink, background = Canvas, onBackground = TextMain,
    surface = Color.White, onSurface = TextMain, secondary = Ink,
    surfaceVariant = Soft, onSurfaceVariant = Muted
)

@Composable
fun TempoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TempoColors, typography = Typography(), content = content)
}
