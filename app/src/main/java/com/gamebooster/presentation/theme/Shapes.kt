package com.gamebooster.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

// Cyberpunk Shapes
object CyberpunkShapes {

    // Standard rounded corners
    val Small = RoundedCornerShape(4.dp)
    val Medium = RoundedCornerShape(12.dp)
    val Large = RoundedCornerShape(20.dp)
    val ExtraLarge = RoundedCornerShape(28.dp)
    val Full = RoundedCornerShape(9999.dp)

    // Cyberpunk specific - sharp corners with subtle glow
    val CyberCard = RoundedCornerShape(16.dp)
    val CyberButton = RoundedCornerShape(10.dp)
    val CyberPanel = RoundedCornerShape(24.dp)
    val CyberGauge = RoundedCornerShape(50.dp)

    // Overlay shapes
    val OverlayBubble = RoundedCornerShape(28.dp)
    val OverlayPanel = RoundedCornerShape(20.dp)
    val OverlayDock = RoundedCornerShape(16.dp)
}