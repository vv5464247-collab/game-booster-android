package com.gamebooster.presentation.permissions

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
import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.spring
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.gamebooster.presentation.theme.CyberpunkColors
import com.gamebooster.presentation.theme.CyberpunkShapes
import com.gamebooster.presentation.theme.CyberpunkTheme
import com.gamebooster.presentation.theme.CyberpunkTypography
import com.gamebooster.presentation.theme.GlassCard
import com.gamebooster.presentation.theme.NeonButton
import com.gamebooster.presentation.theme.NeonOutlineButton

@Composable
fun PermissionOnboardingScreen(
    viewModel: PermissionViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val overlayGranted by viewModel.overlayPermission.collectAsStateWithLifecycle()
    val usageStatsGranted by viewModel.usageStatsPermission.collectAsStateWithLifecycle()
    val writeSettingsGranted by viewModel.writeSettingsPermission.collectAsStateWithLifecycle()
    val notificationPolicyGranted by viewModel.notificationPolicyPermission.collectAsStateWithLifecycle()
    val vpnGranted by viewModel.vpnPermission.collectAsStateWithLifecycle()
    val currentStep by viewModel.currentStep.collectAsStateWithLifecycle()
    val allGranted by viewModel.allGranted.collectAsStateWithLifecycle()

    // Check permissions on first composition
    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.checkPermissions(context)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        PermissionHeader(
            currentStep = currentStep,
            totalSteps = 4
        )

        // Permission Steps
        PermissionStep(
            step = 0,
            currentStep = currentStep,
            title = "DISPLAY OVER OTHER APPS",
            description = "Required for the floating in-game HUD overlay to show real-time stats and quick controls while gaming.",
            icon = androidx.compose.material.icons.Icons.Default.PictureInPictureAlt,
            isGranted = overlayGranted,
            onRequest = { viewModel.requestOverlayPermission(context as? android.app.Activity) },
            onNext = { viewModel.nextStep() }
        )

        PermissionStep(
            step = 1,
            currentStep = currentStep,
            title = "USAGE ACCESS",
            description = "Allows the app to detect when a game is launched and automatically activate boost mode and overlay.",
            icon = androidx.compose.material.icons.Icons.Default.Apps,
            isGranted = usageStatsGranted,
            onRequest = { viewModel.requestUsageStatsPermission(context as? android.app.Activity) },
            onNext = { viewModel.nextStep() }
        )

        PermissionStep(
            step = 2,
            currentStep = currentStep,
            title = "MODIFY SYSTEM SETTINGS",
            description = "Needed for auto-brightness lock and other system-level optimizations during gameplay.",
            icon = androidx.compose.material.icons.Icons.Default.Settings,
            isGranted = writeSettingsGranted,
            onRequest = { viewModel.requestWriteSettingsPermission(context as? android.app.Activity) },
            onNext = { viewModel.nextStep() }
        )

        PermissionStep(
            step = 3,
            currentStep = currentStep,
            title = "DO NOT DISTURB ACCESS",
            description = "Enables automatic DND mode when gaming to prevent notifications from interrupting your session.",
            icon = androidx.compose.material.icons.Icons.Default.DoNotDisturbOn,
            isGranted = notificationPolicyGranted,
            onRequest = { viewModel.requestNotificationPolicyPermission(context as? android.app.Activity) },
            onNext = { viewModel.nextStep() }
        )

        // VPN Step (shown after all 4)
        if (currentStep >= 4) {
            VpnPermissionStep(
                isGranted = vpnGranted,
                onRequest = { viewModel.requestVpnPermission(context as? android.app.Activity) },
                onComplete = onComplete
            )
        }

        // Navigation
        PermissionNavigation(
            currentStep = currentStep,
            totalSteps = 5,
            allGranted = allGranted,
            onPrevious = { viewModel.previousStep() },
            onNext = {
                if (currentStep < 4) {
                    viewModel.nextStep()
                }
            },
            onComplete = onComplete
        )
    }
}

@Composable
fun PermissionHeader(
    currentStep: Int,
    totalSteps: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "PERMISSIONS REQUIRED",
            style = CyberpunkTypography.NeonTitle.copy(fontSize = 20.sp)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

        // Progress indicator
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            (0 until totalSteps).forEach { index ->
                val isActive = index <= currentStep
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (isActive) CyberpunkColors.PrimaryNeon
                            else CyberpunkColors.GaugeTrack
                        )
                        .animateContentSize()
                )
            }
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "STEP ${(currentStep + 1).coerceAtMost(totalSteps)} OF $totalSteps",
            style = CyberpunkTypography.NeonLabel.copy(color = CyberpunkColors.TextMuted)
        )
    }
}

@Composable
fun PermissionStep(
    step: Int,
    currentStep: Int,
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isGranted: Boolean,
    onRequest: () -> Unit,
    onNext: () -> Unit
) {
    val isVisible = step == currentStep
    val isCompleted = step < currentStep

    if (!isVisible && !isCompleted) return

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(CyberpunkShapes.CyberCard)
            .padding(20.dp)
            .animateContentSize()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Step indicator
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = CyberpunkColors.AccentGreen,
                            modifier = Modifier.size(32.dp)
                        )
                    } else {
                        Text(
                            text = "${step + 1}",
                            style = CyberpunkTypography.DisplaySmall.copy(
                                color = CyberpunkColors.PrimaryNeon,
                                fontSize = 24.sp
                            )
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isGranted) CyberpunkColors.AccentGreen else CyberpunkColors.PrimaryNeon,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(text = title, style = CyberpunkTypography.HeadlineSmall)
                    }
                    Text(
                        text = description,
                        style = CyberpunkTypography.BodyMedium.copy(color = CyberpunkColors.TextSecondary)
                    )
                }

                // Status indicator
                Box(
                    modifier = Modifier.size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isGranted) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                            contentDescription = "Granted",
                            tint = CyberpunkColors.AccentGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    } else if (isCompleted) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Close,
                            contentDescription = "Not granted",
                            tint = CyberpunkColors.AccentRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Action buttons
            if (isVisible && !isGranted) {
                NeonButton(
                    onClick = onRequest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "GRANT PERMISSION", style = CyberpunkTypography.ButtonText)
                    }
                }
            } else if (isVisible && isGranted) {
                NeonOutlineButton(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = CyberpunkColors.AccentGreen,
                    contentColor = CyberpunkColors.AccentGreen
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "CONTINUE", style = CyberpunkTypography.ButtonText)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VpnPermissionStep(
    isGranted: Boolean,
    onRequest: () -> Unit,
    onComplete: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(CyberpunkShapes.CyberCard)
            .padding(20.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "5", style = CyberpunkTypography.DisplaySmall.copy(color = CyberpunkColors.SecondaryNeon, fontSize = 24.sp))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Shield,
                            contentDescription = null,
                            tint = CyberpunkColors.SecondaryNeon,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(text = "NETWORK FIREWALL (VPN)", style = CyberpunkTypography.HeadlineSmall)
                    }
                    Text(
                        text = "Creates a local VPN to block background data for non-gaming apps, preventing ping spikes. Includes gaming DNS switcher.",
                        style = CyberpunkTypography.BodyMedium.copy(color = CyberpunkColors.TextSecondary)
                    )
                }

                if (isGranted) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                        contentDescription = "Granted",
                        tint = CyberpunkColors.AccentGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            if (!isGranted) {
                NeonButton(
                    onClick = onRequest,
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = CyberpunkColors.SecondaryNeon,
                        contentColor = CyberpunkColors.TextOnNeon
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.VpnLock,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "ENABLE VPN FIREWALL", style = CyberpunkTypography.ButtonText)
                    }
                }
            } else {
                NeonButton(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "LAUNCH NEXUS BOOSTER", style = CyberpunkTypography.ButtonText)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.RocketLaunch,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionNavigation(
    currentStep: Int,
    totalSteps: Int,
    allGranted: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit
) {
    if (currentStep == 0) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (currentStep > 0) {
            NeonOutlineButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "BACK", style = CyberpunkTypography.ButtonText)
                }
            }
        }

        if (currentStep >= totalSteps - 1 && allGranted) {
            NeonButton(
                onClick = onComplete,
                modifier = Modifier.weight(1f).padding(start = 8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "FINISH", style = CyberpunkTypography.ButtonText)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else if (currentStep < totalSteps - 1) {
            NeonButton(
                onClick = onNext,
                modifier = Modifier.weight(1f).padding(start = 8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "NEXT", style = CyberpunkTypography.ButtonText)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
