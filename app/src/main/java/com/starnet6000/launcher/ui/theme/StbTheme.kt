package com.starnet6000.launcher.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

object StbColors {
    val DeepNight = Color(0xFF06080F)
    val SurfaceCard = Color(0xFF111728)
    val Gold = Color(0xFFF59E0B)
    val GoldLight = Color(0xFFFCD34D)
    val Sky = Color(0xFF38BDF8)
    val Emerald = Color(0xFF10B981)
    val Rose = Color(0xFFF43F5E)
    val Indigo = Color(0xFF6366F1)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xC0F8FAFC)
    val TextMuted = Color(0x88CBD5E1)
}

@OptIn(ExperimentalTvMaterial3Api::class)
private val StarNetDarkScheme = darkColorScheme(
    primary = StbColors.Gold,
    onPrimary = Color(0xFF090D16),
    secondary = StbColors.Sky,
    onSecondary = Color(0xFF04131E),
    tertiary = StbColors.Emerald,
    background = StbColors.DeepNight,
    onBackground = StbColors.TextPrimary,
    surface = StbColors.SurfaceCard,
    onSurface = StbColors.TextPrimary,
    surfaceVariant = Color(0xFF1C2338),
    onSurfaceVariant = StbColors.TextSecondary,
    error = StbColors.Rose,
    onError = Color.White
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun StarNet6000Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StarNetDarkScheme,
        content = content
    )
}
