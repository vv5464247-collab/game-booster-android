package com.gamebooster.presentation.dashboard.components

import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.collectAsState

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawArc
import androidx.compose.ui.graphics.drawscope.drawCircle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebooster.presentation.theme.CyberpunkColors
import com.gamebooster.presentation.theme.CyberpunkTypography
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.runtime.collectAsStateWithLifecycle

@Composable
fun CircularGauge(
    modifier: Modifier = Modifier.size(120.dp),
    progress: Float, // 0f to 1f
    label: String,
    valueText: String,
    unit: String = "",
    gaugeColor: Color = CyberpunkColors.PrimaryNeon,
    trackColor: Color = CyberpunkColors.GaugeTrack,
    showGlow: Boolean = true,
    animate: Boolean = true
) {
    val animatedProgress by remember { mutableStateOf(progress) }
    val displayProgress = if (animate) {
        animateFloatAsState(progress, animationSpec = spring(dampingRatio = 0.8f, stiffness = 200f)).value
    } else {
        progress
    }

    val sweepAngle = displayProgress * 360f
    val startAngle = -90f

    Canvas(
        modifier = modifier
            .drawBehind {
                // Outer glow effect
                if (showGlow && progress > 0) {
                    val glowRadius = (size.minDimension / 2 + 8).dp.toPx()
                    drawCircle(
                        color = gaugeColor.copy(alpha = 0.15f),
                        radius = glowRadius,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 16.dp.toPx())
                    )
                    drawCircle(
                        color = gaugeColor.copy(alpha = 0.08f),
                        radius = glowRadius + 8.dp.toPx(),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 24.dp.toPx())
                    )
                }
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = (size.minDimension / 2f) - 8.dp.toPx()
        val strokeWidth = 8.dp.toPx()

        // Track circle
        drawCircle(
            color = trackColor,
            center = center,
            radius = radius,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )

        // Progress arc
        drawArc(
            color = gaugeColor,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size((radius * 2).toFloat(), (radius * 2).toFloat()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )

        // Inner glow on progress end
        if (progress > 0.1f) {
            val angleRad = Math.toRadians((startAngle + sweepAngle).toDouble())
            val endX = center.x + radius * Math.cos(angleRad).toFloat()
            val endY = center.y + radius * Math.sin(angleRad).toFloat()
            drawCircle(
                color = gaugeColor.copy(alpha = 0.6f),
                center = Offset(endX, endY),
                radius = strokeWidth * 0.8f
            )
        }
    }

    // Center content
    androidx.compose.foundation.layout.Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            androidx.compose.material3.Text(
                text = valueText,
                style = CyberpunkTypography.MetricValue.copy(
                    color = gaugeColor
                ),
                textAlign = TextAlign.Center
            )
            if (unit.isNotBlank()) {
                androidx.compose.material3.Text(
                    text = unit,
                    style = CyberpunkTypography.MetricLabel.copy(
                        color = CyberpunkColors.TextSecondary
                    ),
                    textAlign = TextAlign.Center
                )
            }
            androidx.compose.material3.Text(
                text = label,
                style = CyberpunkTypography.NeonLabel.copy(
                    color = CyberpunkColors.TextMuted
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

// Specialized gauges for specific metrics
@Composable
fun RamGauge(
    modifier: Modifier = Modifier.size(120.dp),
    usagePercent: Float,
    usedGb: String,
    totalGb: String
) {
    val color = when {
        usagePercent < 60f -> CyberpunkColors.GaugeLow
        usagePercent < 80f -> CyberpunkColors.GaugeMedium
        usagePercent < 95f -> CyberpunkColors.GaugeHigh
        else -> CyberpunkColors.GaugeCritical
    }

    CircularGauge(
        modifier = modifier,
        progress = usagePercent / 100f,
        label = "RAM",
        valueText = "$usedGb / $totalGb",
        unit = "${usagePercent.toInt()}%",
        gaugeColor = color
    )
}

@Composable
fun CpuGauge(
    modifier: Modifier = Modifier.size(120.dp),
    loadPercent: Float,
    temperature: Float
) {
    val color = when {
        loadPercent < 50f -> CyberpunkColors.GaugeLow
        loadPercent < 75f -> CyberpunkColors.GaugeMedium
        loadPercent < 90f -> CyberpunkColors.GaugeHigh
        else -> CyberpunkColors.GaugeCritical
    }

    CircularGauge(
        modifier = modifier,
        progress = loadPercent / 100f,
        label = "CPU",
        valueText = "${loadPercent.toInt()}%",
        unit = "${temperature.toInt()}°C",
        gaugeColor = color
    )
}

@Composable
fun TempGauge(
    modifier: Modifier = Modifier.size(120.dp),
    temperature: Float,
    isThrottling: Boolean
) {
    val color = when {
        temperature < 35f -> CyberpunkColors.GaugeLow
        temperature < 45f -> CyberpunkColors.GaugeMedium
        temperature < 55f -> CyberpunkColors.GaugeHigh
        else -> CyberpunkColors.GaugeCritical
    }

    CircularGauge(
        modifier = modifier,
        progress = (temperature / 80f).coerceIn(0f, 1f),
        label = if (isThrottling) "THROTTLING" else "TEMP",
        valueText = "${temperature.toInt()}°C",
        gaugeColor = color,
        showGlow = isThrottling
    )
}

@Composable
fun PingGauge(
    modifier: Modifier = Modifier.size(120.dp),
    pingMs: Int,
    packetLoss: Float
) {
    val color = when {
        pingMs <= 0 -> CyberpunkColors.TextMuted
        pingMs < 50 -> CyberpunkColors.GaugeLow
        pingMs < 100 -> CyberpunkColors.GaugeMedium
        pingMs < 200 -> CyberpunkColors.GaugeHigh
        else -> CyberpunkColors.GaugeCritical
    }

    val displayPing = if (pingMs <= 0) "--" else pingMs.toString()
    val displayUnit = if (pingMs <= 0) "ms" else "ms"

    CircularGauge(
        modifier = modifier,
        progress = if (pingMs <= 0) 0f else (1f - (pingMs / 300f).coerceIn(0f, 1f)),
        label = if (packetLoss > 0f) "PACKET LOSS" else "PING",
        valueText = displayPing,
        unit = displayUnit,
        gaugeColor = color,
        showGlow = packetLoss > 0f
    )
}
