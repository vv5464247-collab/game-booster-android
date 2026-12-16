package com.gamebooster.presentation.dashboard.components

import androidx.compose.foundation.border

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material.icons.filled.Wifi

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebooster.data.model.SystemStats
import com.gamebooster.presentation.theme.CyberpunkColors
import com.gamebooster.presentation.theme.CyberpunkShapes
import com.gamebooster.presentation.theme.CyberpunkTypography
import com.gamebooster.presentation.theme.GlassCard

@Composable
fun StatsGrid(
    modifier: Modifier = Modifier,
    stats: SystemStats
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Battery Tile
        StatTile(
            modifier = Modifier.weight(1f),
            icon = androidx.compose.material.icons.Icons.Default.BatteryChargingFull,
            label = "BATTERY",
            value = "${stats.batteryLevel}%",
            subValue = "${stats.batteryTemperature.toInt()}°C",
            color = when {
                stats.batteryLevel < 20 -> CyberpunkColors.AccentRed
                stats.batteryLevel < 50 -> CyberpunkColors.AccentOrange
                else -> CyberpunkColors.AccentGreen
            }
        )

        // Network Tile
        StatTile(
            modifier = Modifier.weight(1f),
            icon = androidx.compose.material.icons.Icons.Default.Wifi,
            label = if (stats.networkPacketLoss > 0) "PKT LOSS" else "NETWORK",
            value = if (stats.networkPing <= 0) "--" else "${stats.networkPing}",
            subValue = if (stats.networkPing <= 0) "ms" else "ms",
            color = when {
                stats.networkPing <= 0 -> CyberpunkColors.TextMuted
                stats.networkPing < 50 -> CyberpunkColors.AccentGreen
                stats.networkPing < 100 -> CyberpunkColors.AccentOrange
                else -> CyberpunkColors.AccentRed
            }
        )

        // FPS Tile
        StatTile(
            modifier = Modifier.weight(1f),
            icon = androidx.compose.material.icons.Icons.Default.VideogameAsset,
            label = "FPS",
            value = if (stats.fps <= 0) "--" else stats.fps.toString(),
            subValue = "FPS",
            color = when {
                stats.fps <= 0 -> CyberpunkColors.TextMuted
                stats.fps >= 55 -> CyberpunkColors.AccentGreen
                stats.fps >= 30 -> CyberpunkColors.AccentOrange
                else -> CyberpunkColors.AccentRed
            }
        )

        // Throttling Tile
        StatTile(
            modifier = Modifier.weight(1f),
            icon = androidx.compose.material.icons.Icons.Default.DeviceThermostat,
            label = if (stats.isThrottling) "THROTTLING" else "THERMAL",
            value = if (stats.isThrottling) "!!" else "OK",
            subValue = "STATUS",
            color = if (stats.isThrottling) CyberpunkColors.AccentRed else CyberpunkColors.AccentGreen
        )
    }
}

@Composable
fun StatTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    subValue: String,
    color: Color
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(CyberpunkShapes.CyberCard)
            .border(
                width = 1.dp,
                color = color.copy(alpha = 0.4f)
            ),
        elevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = CyberpunkTypography.NeonLabel.copy(color = CyberpunkColors.TextMuted)
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = value,
                    style = CyberpunkTypography.MetricValue.copy(
                        fontSize = 20.sp,
                        color = color
                    )
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = subValue,
                    style = CyberpunkTypography.MetricLabel.copy(
                        color = CyberpunkColors.TextMuted
                    )
                )
            }
        }
    }
}

@Composable
fun QuickToggleTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    enabledColor: Color = CyberpunkColors.PrimaryNeon,
    disabledColor: Color = CyberpunkColors.TextMuted
) {
    val color = if (isEnabled) enabledColor else disabledColor

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(CyberpunkShapes.CyberCard)
            .border(
                width = 1.dp,
                color = color.copy(alpha = if (isEnabled) 0.4f else 0.2f)
            ),
        elevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = label,
                    style = CyberpunkTypography.TitleSmall.copy(color = if (isEnabled) CyberpunkColors.TextPrimary else CyberpunkColors.TextMuted),
                    modifier = Modifier.weight(1f)
                )
                androidx.compose.material3.Switch(
                    checked = isEnabled,
                    onCheckedChange = onToggle,
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = enabledColor,
                        checkedTrackColor = enabledColor.copy(alpha = 0.3f),
                        uncheckedThumbColor = disabledColor,
                        uncheckedTrackColor = disabledColor.copy(alpha = 0.2f)
                    )
                )
            }
        }
    }
}
