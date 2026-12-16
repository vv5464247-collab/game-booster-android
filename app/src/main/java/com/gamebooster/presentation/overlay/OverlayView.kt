package com.gamebooster.presentation.overlay

import androidx.compose.foundation.layout.ColumnScope

import androidx.compose.ui.graphics.graphicsLayer

import androidx.compose.foundation.clickable

import androidx.compose.foundation.border


import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Videocam

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebooster.data.model.QuickApp
import com.gamebooster.data.model.SystemStats
import com.gamebooster.presentation.theme.CyberpunkColors
import com.gamebooster.presentation.theme.CyberpunkShapes
import com.gamebooster.presentation.theme.CyberpunkTheme
import com.gamebooster.presentation.theme.CyberpunkTypography
import com.gamebooster.presentation.theme.GlassCard
import com.gamebooster.presentation.theme.NeonButton
import com.gamebooster.presentation.theme.NeonOutlineButton

@Composable
fun OverlayView(
    viewModel: OverlayViewModel,
    onClose: () -> Unit
) {
    val stats by viewModel.systemStats.collectAsStateWithLifecycle()
    val quickApps by viewModel.quickApps.collectAsStateWithLifecycle()
    val dndEnabled by viewModel.dndEnabled.collectAsStateWithLifecycle()
    val brightnessLockEnabled by viewModel.brightnessLockEnabled.collectAsStateWithLifecycle()
    val mistouchPreventionEnabled by viewModel.mistouchPreventionEnabled.collectAsStateWithLifecycle()
    val isBoosting by viewModel.isBoosting.collectAsStateWithLifecycle()
    val vpnEnabled by viewModel.vpnEnabled.collectAsStateWithLifecycle()

    CyberpunkTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header with close button
                OverlayHeader(onClose = onClose)

                // Metrics Row
                OverlayMetricsRow(stats = stats)

                // Quick Boost Button
                QuickBoostButton(
                    modifier = Modifier.fillMaxWidth(),
                    isLoading = isBoosting,
                    onClick = { viewModel.quickBoost() }
                )

                // Quick Toggles
                OverlayTogglesRow(
                    dndEnabled = dndEnabled,
                    onDndToggle = { viewModel.toggleDnd() },
                    brightnessLockEnabled = brightnessLockEnabled,
                    onBrightnessLockToggle = { viewModel.toggleBrightnessLock() },
                    mistouchPreventionEnabled = mistouchPreventionEnabled,
                    onMistouchToggle = { viewModel.toggleMistouchPrevention() },
                    vpnEnabled = vpnEnabled,
                    onVpnToggle = { viewModel.toggleVpn() }
                )

                // Mini App Dock
                MiniAppDock(
                    quickApps = quickApps,
                    onAppClick = { viewModel.launchQuickApp(it) }
                )

                // Screenshot/Record
                MediaControlsRow(
                    onScreenshot = { viewModel.takeScreenshot() },
                    onRecord = { viewModel.startScreenRecord() }
                )
            }
        }
    }
}

@Composable
fun OverlayHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "NEXUS HUD", style = CyberpunkTypography.NeonLabel.copy(fontSize = 14.sp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "LIVE", style = CyberpunkTypography.NeonLabel.copy(
                color = CyberpunkColors.AccentGreen,
                fontSize = 10.sp
            ))
            NeonOutlineButton(
                onClick = onClose,
                modifier = Modifier.size(36.dp),
                borderColor = CyberpunkColors.AccentRed,
                contentColor = CyberpunkColors.AccentRed
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Close,
                    contentDescription = "Close",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun OverlayMetricsRow(stats: SystemStats) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // FPS
        MiniMetricTile(
            label = "FPS",
            value = if (stats.fps <= 0) "--" else stats.fps.toString(),
            color = when {
                stats.fps <= 0 -> CyberpunkColors.TextMuted
                stats.fps >= 55 -> CyberpunkColors.AccentGreen
                stats.fps >= 30 -> CyberpunkColors.AccentOrange
                else -> CyberpunkColors.AccentRed
            }
        )

        // Ping
        MiniMetricTile(
            label = "PING",
            value = if (stats.networkPing <= 0) "--" else "${stats.networkPing}ms",
            color = when {
                stats.networkPing <= 0 -> CyberpunkColors.TextMuted
                stats.networkPing < 50 -> CyberpunkColors.AccentGreen
                stats.networkPing < 100 -> CyberpunkColors.AccentOrange
                else -> CyberpunkColors.AccentRed
            }
        )

        // Battery
        MiniMetricTile(
            label = "BAT",
            value = "${stats.batteryLevel}%",
            color = when {
                stats.batteryLevel < 20 -> CyberpunkColors.AccentRed
                stats.batteryLevel < 50 -> CyberpunkColors.AccentOrange
                else -> CyberpunkColors.AccentGreen
            }
        )

        // CPU Temp
        MiniMetricTile(
            label = "TEMP",
            value = "${stats.cpuTemperature.toInt()}°C",
            color = when {
                stats.cpuTemperature < 40 -> CyberpunkColors.AccentGreen
                stats.cpuTemperature < 50 -> CyberpunkColors.AccentOrange
                else -> CyberpunkColors.AccentRed
            }
        )
    }
}

@Composable
fun MiniMetricTile(
    label: String,
    value: String,
    color: Color
) {
    GlassCard(
        modifier = Modifier
            .weight(1f)
            .height(56.dp)
            .clip(CyberpunkShapes.CyberCard)
            .border(
                width = 1.dp,
                color = color.copy(alpha = 0.3f)
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = CyberpunkTypography.MetricValue.copy(fontSize = 16.sp, color = color))
            Text(text = label, style = CyberpunkTypography.NeonLabel.copy(fontSize = 8.sp, color = CyberpunkColors.TextMuted))
        }
    }
}

@Composable
fun OverlayTogglesRow(
    dndEnabled: Boolean,
    onDndToggle: () -> Unit,
    brightnessLockEnabled: Boolean,
    onBrightnessLockToggle: () -> Unit,
    mistouchPreventionEnabled: Boolean,
    onMistouchToggle: () -> Unit,
    vpnEnabled: Boolean,
    onVpnToggle: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniToggle(
                icon = androidx.compose.material.icons.Icons.Default.DoNotDisturbOn,
                label = "DND",
                isEnabled = dndEnabled,
                onToggle = onDndToggle,
                color = CyberpunkColors.AccentGreen
            )
            MiniToggle(
                icon = androidx.compose.material.icons.Icons.Default.BrightnessHigh,
                label = "BRIGHT",
                isEnabled = brightnessLockEnabled,
                onToggle = onBrightnessLockToggle,
                color = CyberpunkColors.AccentOrange
            )
            MiniToggle(
                icon = androidx.compose.material.icons.Icons.Default.TouchApp,
                label = "TOUCH",
                isEnabled = mistouchPreventionEnabled,
                onToggle = onMistouchToggle,
                color = CyberpunkColors.SecondaryNeon
            )
            MiniToggle(
                icon = androidx.compose.material.icons.Icons.Default.Shield,
                label = "VPN",
                isEnabled = vpnEnabled,
                onToggle = onVpnToggle,
                color = CyberpunkColors.PrimaryNeon
            )
        }
    }
}

@Composable
fun MiniToggle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isEnabled: Boolean,
    onToggle: () -> Unit,
    color: Color
) {
    GlassCard(
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .clip(CyberpunkShapes.CyberCard)
            .border(
                width = 1.dp,
                color = color.copy(alpha = if (isEnabled) 0.4f else 0.2f)
            )
            .clickable(onClick = onToggle)
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isEnabled) color else CyberpunkColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = CyberpunkTypography.LabelSmall.copy(
                    color = if (isEnabled) CyberpunkColors.TextPrimary else CyberpunkColors.TextMuted
                )
            )
        }
    }
}

@Composable
fun MiniAppDock(
    quickApps: List<QuickApp>,
    onAppClick: (QuickApp) -> Unit
) {
    val enabledApps = quickApps.filter { it.isEnabled && it.packageName.isNotBlank() }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CyberpunkShapes.CyberCard)
            .border(width = 1.dp, color = CyberpunkColors.PrimaryNeon.copy(alpha = 0.3f))
            .padding(12.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "QUICK APPS", style = CyberpunkTypography.NeonLabel)
                Text(text = "${enabledApps.size}/5", style = CyberpunkTypography.NeonLabel.copy(color = CyberpunkColors.PrimaryNeon))
            }

            if (enabledApps.isEmpty()) {
                Text(
                    text = "Add apps in Settings > Quick Apps Dock",
                    style = CyberpunkTypography.BodySmall.copy(color = CyberpunkColors.TextMuted),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    enabledApps.forEach { app ->
                        MiniAppIcon(
                            app = app,
                            onClick = { onAppClick(app) }
                        )
                    }

                    // Empty slots indicator
                    val emptySlots = 5 - enabledApps.size
                    if (emptySlots > 0) {
                        repeat(emptySlots) {
                            MiniAppIcon(app = null, onClick = {})
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniAppIcon(
    app: QuickApp?,
    onClick: () -> Unit
) {
    val isEmpty = app == null

    GlassCard(
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .clip(CyberpunkShapes.CyberCard)
            .border(
                width = 1.dp,
                color = if (isEmpty) CyberpunkColors.TextMuted.copy(alpha = 0.2f) else CyberpunkColors.PrimaryNeon.copy(alpha = 0.3f)
            )
            .clickable(enabled = !isEmpty, onClick = onClick)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isEmpty) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Add,
                    contentDescription = "Add App",
                    tint = CyberpunkColors.TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberpunkColors.SurfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Apps,
                        contentDescription = null,
                        tint = CyberpunkColors.PrimaryNeon,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MediaControlsRow(
    onScreenshot: () -> Unit,
    onRecord: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NeonOutlineButton(
            onClick = onScreenshot,
            modifier = Modifier.weight(1f).height(44.dp),
            borderColor = CyberpunkColors.SecondaryNeon,
            contentColor = CyberpunkColors.SecondaryNeon
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(6.dp))
                Text(text = "SCREENSHOT", style = CyberpunkTypography.LabelSmall)
            }
        }

        NeonOutlineButton(
            onClick = onRecord,
            modifier = Modifier.weight(1f).height(44.dp),
            borderColor = CyberpunkColors.AccentRed,
            contentColor = CyberpunkColors.AccentRed
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Videocam,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(6.dp))
                Text(text = "RECORD", style = CyberpunkTypography.LabelSmall)
            }
        }
    }
}

@Composable
fun FloatingBubble(
    onClick: () -> Unit,
    isPanelOpen: Boolean
) {
    val scale = if (isPanelOpen) 0f else 1f
    val rotation = if (isPanelOpen) 45f else 0f

    GlassCard(
        modifier = Modifier
            .size(56.dp)
            .clip(CyberpunkShapes.OverlayBubble)
            .border(width = 2.dp, color = CyberpunkColors.PrimaryNeon)
            .clickable(onClick = onClick)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = rotation
            }
            .animateContentSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPanelOpen) {
                    androidx.compose.material.icons.Icons.Default.Close
                } else {
                    androidx.compose.material.icons.Icons.Default.RocketLaunch
                },
                contentDescription = if (isPanelOpen) "Close" else "Open Overlay",
                tint = CyberpunkColors.PrimaryNeon,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}


@androidx.compose.runtime.Composable
fun OverlayBubble(
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    onClick: () -> Unit = {}
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .androidx.compose.ui.draw.clip(androidx.compose.foundation.shape.CircleShape)
            .androidx.compose.foundation.background(com.gamebooster.presentation.theme.CyberpunkColors.PrimaryNeon)
            .androidx.compose.foundation.clickable(onClick = onClick),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.material3.Text(
            text = "GB",
            color = com.gamebooster.presentation.theme.CyberpunkColors.TextOnNeon
        )
    }
}
