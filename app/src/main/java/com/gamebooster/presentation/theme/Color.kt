package com.gamebooster.presentation.theme

import androidx.compose.ui.graphics.Color

// Cyberpunk Color Palette
object CyberpunkColors {

    // Backgrounds
    val Background = Color(0xFF0A0A0F)        // AMOLED Black
    val Surface = Color(0xFF12121A)           // Dark Surface
    val SurfaceVariant = Color(0xFF1A1A2E)    // Elevated Surface
    val CardBackground = Color(0xFF161622)    // Card Background
    val CardBorder = Color(0xFF00F0FF)        // Neon Cyan Border

    // Primary Neon Colors
    val PrimaryNeon = Color(0xFF00F0FF)       // Neon Cyan
    val PrimaryNeonDim = Color(0x4400F0FF)    // Dim Neon Cyan
    val SecondaryNeon = Color(0xFF8A2BE2)     // Electric Purple
    val SecondaryNeonDim = Color(0x448A2BE2)  // Dim Electric Purple

    // Accent Colors
    val AccentGreen = Color(0xFF00FF88)       // Success Green
    val AccentGreenDim = Color(0x4400FF88)
    val AccentRed = Color(0xFFFF2D55)         // Warning Red
    val AccentRedDim = Color(0xFFFF2D55)
    val AccentOrange = Color(0xFFFFB800)      // Warning Orange
    val AccentOrangeDim = Color(0x44FFB800)

    // Text Colors
    val TextPrimary = Color(0xFFFFFFFF)       // Pure White
    val TextSecondary = Color(0xFFB0B0C8)     // Muted White
    val TextMuted = Color(0xFF6A6A8A)         // Dim Text
    val TextOnNeon = Color(0xFF0A0A0F)        // Dark text on neon

    // Glassmorphism
    val GlassBackground = Color(0x22FFFFFF)   // 13% White
    val GlassBorder = Color(0x3300F0FF)       // 20% Neon Cyan
    val GlassHighlight = Color(0x1AFFFFFF)    // 10% White

    // Status Colors
    val Success = AccentGreen
    val Warning = AccentOrange
    val Error = AccentRed
    val Info = PrimaryNeon

    // Gauge Colors
    val GaugeTrack = Color(0xFF1A1A2E)
    val GaugeLow = AccentGreen
    val GaugeMedium = AccentOrange
    val GaugeHigh = AccentRed
    val GaugeCritical = Color(0xFFFF0033)

    // Overlay specific
    val OverlayBackground = Color(0xCC0A0A0F)  // 80% AMOLED Black
    val OverlayPanel = Color(0xDD12121A)       // 87% Dark Surface
    val OverlayBorder = Color(0x8800F0FF)      // 53% Neon Cyan
}