package com.warungburum.kasir.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CyanPrimary = Color(0xFF0097A7)      // Cyan tegas agar teks putih terbaca jelas
val CyanAccent = Color(0xFF00BCD4)       // Cyan cerah untuk aksen/highlight
val CyanContainer = Color(0xFFE0F7FA)    // Cyan sangat muda untuk latar kartu terpilih
val BackgroundWhite = Color(0xFFFFFFFF)  // Background utama putih bersih
val SurfaceGray = Color(0xFFF7F9FA)      // Abu-abu sangat tipis untuk pembeda kartu
val TextDark = Color(0xFF1A202C)
val TextMuted = Color(0xFF64748B)
val ErrorRed = Color(0xFFD32F2F)

private val WarungColorScheme = lightColorScheme(
    primary = CyanPrimary,
    onPrimary = Color.White,
    primaryContainer = CyanContainer,
    onPrimaryContainer = Color(0xFF006064),
    secondary = CyanAccent,
    background = BackgroundWhite,
    onBackground = TextDark,
    surface = BackgroundWhite,
    onSurface = TextDark,
    surfaceVariant = SurfaceGray,
    error = ErrorRed
)

@Composable
fun KasirWarungTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarungColorScheme,
        content = content
    )
}
