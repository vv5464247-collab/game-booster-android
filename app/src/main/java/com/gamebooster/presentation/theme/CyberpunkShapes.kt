package com.gamebooster.presentation.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object CyberpunkShapes {
    val Small = RoundedCornerShape(4.dp)
    val Medium = RoundedCornerShape(8.dp)
    val Large = RoundedCornerShape(12.dp)
    val ExtraLarge = RoundedCornerShape(16.dp)
    val CyberCard = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp)
    val CyberButton = CutCornerShape(8.dp)

    fun toMaterialShapes(): Shapes = Shapes(
        extraSmall = Small,
        small = Medium,
        medium = Large,
        large = ExtraLarge,
        extraLarge = ExtraLarge
    )
}
