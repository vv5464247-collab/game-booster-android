package com.gamebooster.presentation.settings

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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.gamebooster.data.model.QuickApp
import com.gamebooster.presentation.dashboard.components.QuickToggleTile
import com.gamebooster.presentation.theme.CyberpunkColors
import com.gamebooster.presentation.theme.CyberpunkShapes
import com.gamebooster.presentation.theme.CyberpunkTheme
import com.gamebooster.presentation.theme.CyberpunkTypography
import com.gamebooster.presentation.theme.GlassCard
import com.gamebooster.presentation.theme.NeonButton
import com.gamebooster.presentation.theme.NeonOutlineButton

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onBackClick: () -> Unit
) {
    val quickApps by viewModel.quickApps.collectAsState()
    val dndEnabled by viewModel.dndEnabled.collectAsState()
    val brightnessLockEnabled by viewModel.brightnessLockEnabled.collectAsState()
    val mistouchPreventionEnabled by viewModel.mistouchPreventionEnabled.collectAsState()
    val autoBoostEnabled by viewModel.autoBoostEnabled.collectAsState()
    val vpnEnabled by viewModel.vpnEnabled.collectAsState()
    val selectedDns by viewModel.selectedDns.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        SettingsHeader(onBackClick = onBackClick)

        // Quick Apps Section
        QuickAppsSection(
            quickApps = quickApps,
            onEditClick = { slotIndex -> /* Show app picker */ }
        )

        // Gaming Optimizations
        GamingOptimizationsSection(
            dndEnabled = dndEnabled,
            onDndToggle = { viewModel.toggleDnd(it) },
            brightnessLockEnabled = brightnessLockEnabled,
            onBrightnessLockToggle = { viewModel.toggleBrightnessLock(it) },
            mistouchPreventionEnabled = mistouchPreventionEnabled,
            onMistouchToggle = { viewModel.toggleMistouchPrevention(it) },
            autoBoostEnabled = autoBoostEnabled,
            onAutoBoostToggle = { viewModel.toggleAutoBoost(it) }
        )

        // Network Section
        NetworkSection(
            vpnEnabled = vpnEnabled,
            onVpnToggle = { viewModel.toggleVpn(it, null) },
            selectedDns = selectedDns,
            onDnsChange = { viewModel.setSelectedDns(it) }
        )

        // About Section
        AboutSection()
    }
}

@Composable
fun SettingsHeader(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NeonOutlineButton(
            onClick = onBackClick,
            modifier = Modifier.width(48.dp).height(48.dp)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = "SETTINGS",
            style = CyberpunkTypography.NeonTitle.copy(fontSize = 20.sp)
        )

        Box(modifier = Modifier.width(48.dp))
    }
}

@Composable
fun QuickAppsSection(
    quickApps: List<QuickApp>,
    onEditClick: (Int) -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(CyberpunkShapes.CyberCard)
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "QUICK APPS DOCK", style = CyberpunkTypography.NeonLabel)
                Text(text = "${quickApps.count { it.isEnabled }}/5", style = CyberpunkTypography.NeonLabel.copy(color = CyberpunkColors.PrimaryNeon))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickApps.forEachIndexed { index, app ->
                    QuickAppSlot(
                        modifier = Modifier.weight(1f),
                        slotIndex = index,
                        app = app,
                        onClick = { onEditClick(index) }
                    )
                }
            }
        }
    }
}

@Composable
fun QuickAppSlot(
    modifier: Modifier,
    slotIndex: Int,
    app: QuickApp,
    onClick: () -> Unit
) {
    val isEmpty = app.packageName.isBlank()

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(CyberpunkShapes.CyberCard)
            .border(
                width = 1.dp,
                color = if (isEmpty) CyberpunkColors.TextMuted.copy(alpha = 0.3f) else CyberpunkColors.PrimaryNeon.copy(alpha = 0.4f)
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isEmpty) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.AddCircleOutline,
                        contentDescription = "Add App",
                        tint = CyberpunkColors.TextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(text = "Slot ${slotIndex + 1}", style = CyberpunkTypography.LabelSmall.copy(color = CyberpunkColors.TextMuted))
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // App icon placeholder
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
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
                    Column(
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = app.label, style = CyberpunkTypography.TitleSmall, maxLines = 1)
                        Text(text = "Tap to change", style = CyberpunkTypography.LabelSmall.copy(color = CyberpunkColors.TextMuted))
                    }
                }
            }
        }
    }
}

@Composable
fun GamingOptimizationsSection(
    dndEnabled: Boolean,
    onDndToggle: (Boolean) -> Unit,
    brightnessLockEnabled: Boolean,
    onBrightnessLockToggle: (Boolean) -> Unit,
    mistouchPreventionEnabled: Boolean,
    onMistouchToggle: (Boolean) -> Unit,
    autoBoostEnabled: Boolean,
    onAutoBoostToggle: (Boolean) -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(CyberpunkShapes.CyberCard)
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "GAMING OPTIMIZATIONS", style = CyberpunkTypography.NeonLabel)

            QuickToggleTile(
                icon = androidx.compose.material.icons.Icons.Default.DoNotDisturbOn,
                label = "Do Not Disturb",
                isEnabled = dndEnabled,
                onToggle = onDndToggle,
                enabledColor = CyberpunkColors.AccentGreen
            )

            QuickToggleTile(
                icon = androidx.compose.material.icons.Icons.Default.BrightnessHigh,
                label = "Auto-Brightness Lock",
                isEnabled = brightnessLockEnabled,
                onToggle = onBrightnessLockToggle,
                enabledColor = CyberpunkColors.AccentOrange
            )

            QuickToggleTile(
                icon = androidx.compose.material.icons.Icons.Default.TouchApp,
                label = "Mistouch Prevention",
                isEnabled = mistouchPreventionEnabled,
                onToggle = onMistouchToggle,
                enabledColor = CyberpunkColors.SecondaryNeon
            )

            QuickToggleTile(
                icon = androidx.compose.material.icons.Icons.Default.FlashOn,
                label = "Auto Boost on Game Launch",
                isEnabled = autoBoostEnabled,
                onToggle = onAutoBoostToggle,
                enabledColor = CyberpunkColors.PrimaryNeon
            )
        }
    }
}

@Composable
fun NetworkSection(
    vpnEnabled: Boolean,
    onVpnToggle: (Boolean) -> Unit,
    selectedDns: Int,
    onDnsChange: (Int) -> Unit
) {
    val dnsProviders = listOf(
        "Cloudflare (1.1.1.1)",
        "Google (8.8.8.8)",
        "Quad9 (9.9.9.9)",
        "OpenDNS (208.67.222.222)",
        "System Default"
    )

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(CyberpunkShapes.CyberCard)
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "NETWORK FIREWALL", style = CyberpunkTypography.NeonLabel)

            QuickToggleTile(
                icon = androidx.compose.material.icons.Icons.Default.Shield,
                label = "Background Data Blocker (VPN)",
                isEnabled = vpnEnabled,
                onToggle = onVpnToggle,
                enabledColor = CyberpunkColors.PrimaryNeon
            )

            // DNS Selector
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "GAMING DNS", style = CyberpunkTypography.LabelMedium)
                    Text(text = dnsProviders[selectedDns], style = CyberpunkTypography.LabelMedium.copy(color = CyberpunkColors.PrimaryNeon))
                }

                androidx.compose.material3.Slider(
                    modifier = Modifier.fillMaxWidth(),
                    value = selectedDns.toFloat(),
                    onValueChange = { onDnsChange(it.roundToInt()) },
                    valueRange = 0f..(dnsProviders.size - 1).toFloat(),
                    steps = (dnsProviders.size - 1),
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        activeTrackColor = CyberpunkColors.PrimaryNeon,
                        activeTickColor = CyberpunkColors.PrimaryNeon,
                        inactiveTrackColor = CyberpunkColors.GaugeTrack,
                        inactiveTickColor = CyberpunkColors.TextMuted,
                        thumbColor = CyberpunkColors.PrimaryNeon
                    )
                )

                // DNS labels
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    dnsProviders.forEachIndexed { index, name ->
                        Text(
                            text = name.split(" ")[0],
                            style = CyberpunkTypography.LabelSmall.copy(
                                color = if (index == selectedDns) CyberpunkColors.PrimaryNeon else CyberpunkColors.TextMuted
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AboutSection() {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(CyberpunkShapes.CyberCard)
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "ABOUT", style = CyberpunkTypography.NeonLabel)

            Row(
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Version", style = CyberpunkTypography.BodyMedium)
                Text(text = "1.0.0", style = CyberpunkTypography.BodyMedium.copy(color = CyberpunkColors.PrimaryNeon))
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Build", style = CyberpunkTypography.BodyMedium)
                Text(text = "NEXUS-2024.12", style = CyberpunkTypography.BodyMedium.copy(color = CyberpunkColors.SecondaryNeon))
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Architecture", style = CyberpunkTypography.BodyMedium)
                Text(text = "MVVM + Hilt + Compose", style = CyberpunkTypography.BodyMedium.copy(color = CyberpunkColors.TextSecondary))
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Nexus Game Booster - Cyberpunk Edition\nOptimized for peak gaming performance",
                style = CyberpunkTypography.BodySmall.copy(color = CyberpunkColors.TextMuted),
                textAlign = TextAlign.Center
            )
        }
    }
}
