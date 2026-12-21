package com.ailab.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SlateBg = Color(0xFF0F172A)        // Abu-abu gelap/slate
val SlateSurface = Color(0xFF1E293B)   // Kartu & panel
val SlateElevated = Color(0xFF334155)  // Border / permukaan sekunder
val NeonCyan = Color(0xFF06B6D4)       // Aksen utama AI
val SoftIndigo = Color(0xFF6366F1)     // Aksen sekunder AI
val EmeraldReward = Color(0xFF10B981)  // Poin / Reward
val CrimsonAlert = Color(0xFFF43F5E)   // Penalti / Jatuh
val AmberWarn = Color(0xFFF59E0B)      // Peringatan / Seri
val TextPrimary = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)

private val AiLabColorScheme = darkColorScheme(
    primary = NeonCyan,
    secondary = SoftIndigo,
    tertiary = EmeraldReward,
    background = SlateBg,
    surface = SlateSurface,
    surfaceVariant = SlateElevated,
    onPrimary = SlateBg,
    onSecondary = TextPrimary,
    onTertiary = SlateBg,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextMuted,
    error = CrimsonAlert
)

@Composable
fun AiLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AiLabColorScheme,
        content = content
    )
}
