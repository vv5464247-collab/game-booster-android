package com.gamebooster.presentation.dashboard.components

import androidx.compose.ui.graphics.graphicsLayer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Sync

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawArc
import androidx.compose.ui.graphics.drawscope.drawCircle
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebooster.presentation.theme.CyberpunkColors
import com.gamebooster.presentation.theme.CyberpunkShapes
import com.gamebooster.presentation.theme.CyberpunkTypography
import com.gamebooster.presentation.theme.NeonButton
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BoostButton(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    ramFreed: Long = 0,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val (scanAngle, setScanAngle) = remember { mutableStateOf(0f) }
    val (pulseScale, setPulseScale) = remember { mutableStateOf(1f) }
    val (borderColor, setBorderColor) = remember { mutableStateOf(CyberpunkColors.PrimaryNeon) }

    // Scanning animation when loading
    LaunchedEffect(isLoading) {
        if (isLoading) {
            // Start scanning animation
            androidx.compose.runtime.mutableStateListOf<Float>().also { list ->
                // We'll use a simple rotation for the scan line
            }
            // Pulse animation
            while (isLoading) {
                setPulseScale(1.05f)
                try { Thread.sleep(100) } catch (e: InterruptedException) { break }
                setPulseScale(1f)
                try { Thread.sleep(900) } catch (e: InterruptedException) { break }
            }
        } else {
            setPulseScale(1f)
        }
    }

    // Color pulse based on ram freed
    val displayBorderColor = if (ramFreed > 0L) {
        CyberpunkColors.AccentGreen
    } else if (isLoading) {
        CyberpunkColors.SecondaryNeon
    } else {
        CyberpunkColors.PrimaryNeon
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(CyberpunkShapes.CyberCard)
            .border(
                width = 3.dp,
                color = displayBorderColor.copy(alpha = if (isLoading) 0.8f else 1f)
            )
            .background(CyberpunkColors.CardBackground)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                enabled = !isLoading,
                onClick = {
                    // Haptic feedback
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Scan line animation when loading
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .graphicsLayer {
                            translationY = (scanAngle / 360f * 140.dp.toPx()) - 70.dp.toPx()
                        }
                        .background(
                            CyberpunkColors.PrimaryNeon.copy(alpha = 0.6f)
                        )
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon with rotation animation
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isLoading) {
                            androidx.compose.material.icons.Icons.Default.Sync
                        } else {
                            androidx.compose.material.icons.Icons.Default.RocketLaunch
                        },
                        contentDescription = if (isLoading) "Boosting..." else "Boost & Launch",
                        tint = displayBorderColor,
                        modifier = Modifier
                            .size(32.dp)
                            .graphicsLayer {
                                rotationZ = if (isLoading) scanAngle else 0f
                            }
                    )
                }

                Column {
                    Text(
                        text = if (isLoading) {
                            "OPTIMIZING SYSTEM..."
                        } else if (ramFreed > 0L) {
                            "BOOSTED! ${formatBytes(ramFreed)} FREED"
                        } else {
                            "BOOST & LAUNCH"
                        },
                        style = CyberpunkTypography.ButtonText.copy(
                            color = if (isLoading) CyberpunkColors.SecondaryNeon else displayBorderColor
                        )
                    )
                    if (!isLoading && ramFreed == 0L) {
                        Text(
                            text = "TAP TO OPTIMIZE & LAUNCH GAME",
                            style = CyberpunkTypography.NeonLabel.copy(color = CyberpunkColors.TextMuted)
                        )
                    } else if (ramFreed > 0L) {
                        Text(
                            text = "READY TO LAUNCH",
                            style = CyberpunkTypography.NeonLabel.copy(color = CyberpunkColors.AccentGreen)
                        )
                    }
                }
            }

            // Progress indicators when loading
            if (isLoading) {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                BoostProgressSteps()
            }
        }
    }
}

@Composable
fun BoostProgressSteps() {
    val steps = listOf(
        "CPU Governor: Performance",
        "RAM: Cleaning caches...",
        "Background: Suspending apps...",
        "Game Mode: Activating...",
        "Network: Optimizing..."
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
    ) {
        steps.forEachIndexed { index, step ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (index < 2) CyberpunkColors.PrimaryNeon
                        else CyberpunkColors.GaugeTrack
                    )
                    .animateContentSize()
            )
        }
    }
}

// Simpler version for overlay
@Composable
fun QuickBoostButton(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current

    NeonButton(
        onClick = {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.Medium)
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        enabled = !isLoading,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (isLoading) CyberpunkColors.SecondaryNeon else CyberpunkColors.PrimaryNeon,
            contentColor = CyberpunkColors.TextOnNeon
        )
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                androidx.compose.material.icons.Icons.Default.Sync
                    
                    .let { vec ->
                        Icon(
                            imageVector = vec,
                            contentDescription = "Loading",
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    rotationZ = (System.currentTimeMillis() % 3600) / 10f
                                }
                        )
                    }
            } else {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Memory,
                    contentDescription = "Boost",
                    modifier = Modifier.size(20.dp)
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isLoading) "BOOSTING..." else "QUICK BOOST",
                style = CyberpunkTypography.ButtonText
            )
        }
    }
}

@Composable
fun AnimatedScanLine(
    modifier: Modifier = Modifier,
    color: Color = CyberpunkColors.PrimaryNeon,
    speed: Float = 1f // rotations per second
) {
    val angle = remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            angle.value = (angle.value + 360f * speed / 60f) % 360f
            try { Thread.sleep(16) } catch (e: InterruptedException) { break }
        }
    }

    Canvas(modifier = modifier) {
        val centerY = size.height / 2f
        val sweepAngle = angle.value
        val startAngle = -90f

        drawArc(
            color = color.copy(alpha = 0.3f),
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(0f, 0f),
            size = Size(size.width, size.height),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
    }
}

private fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1_073_741_824 -> String.format("%.1f GB", bytes / 1_073_741_824.0)
        bytes >= 1_048_576 -> String.format("%.1f MB", bytes / 1_048_576.0)
        bytes >= 1024 -> String.format("%.1f KB", bytes / 1024.0)
        else -> "$bytes B"
    }
}
