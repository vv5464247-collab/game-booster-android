package com.gamebooster.presentation.dashboard

import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamebooster.presentation.dashboard.components.BoostButton
import com.gamebooster.presentation.dashboard.components.CpuGauge
import com.gamebooster.presentation.dashboard.components.PingGauge
import com.gamebooster.presentation.dashboard.components.RamGauge
import com.gamebooster.presentation.dashboard.components.StatsGrid
import com.gamebooster.presentation.dashboard.components.TempGauge

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideogameAssetOff
import androidx.compose.ui.tooling.preview.Preview
import com.gamebooster.domain.usecase.BoostAndLaunchUseCase
import com.gamebooster.domain.usecase.GetGamesUseCase
import com.gamebooster.domain.usecase.OptimizeRamUseCase
import com.gamebooster.domain.usecase.ToggleGameModeUseCase
import com.gamebooster.presentation.dashboard.components.AddGameCard
import com.gamebooster.presentation.dashboard.components.GameCard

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
import com.gamebooster.data.model.GameInfo
import com.gamebooster.data.model.SystemStats
import com.gamebooster.presentation.theme.CyberpunkColors
import com.gamebooster.presentation.theme.CyberpunkShapes
import com.gamebooster.presentation.theme.CyberpunkTheme
import com.gamebooster.presentation.theme.CyberpunkTypography
import com.gamebooster.presentation.theme.GlassCard
import com.gamebooster.presentation.theme.NeonButton
import com.gamebooster.presentation.theme.NeonOutlineButton

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onGameLaunch: (GameInfo) -> Unit,
    onOpenOverlay: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val games by viewModel.games.collectAsStateWithLifecycle()
    val stats by viewModel.systemStats.collectAsStateWithLifecycle()
    val isBoosting by viewModel.isBoosting.collectAsStateWithLifecycle()
    val lastRamFreed by viewModel.lastRamFreed.collectAsStateWithLifecycle()
    val selectedGame by viewModel.selectedGame.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        DashboardHeader(
            onOverlayClick = onOpenOverlay,
            onSettingsClick = onOpenSettings
        )

        // System Gauges
        SystemGaugesRow(stats = stats)

        // Boost Button
        BoostButton(
            modifier = Modifier.padding(horizontal = 16.dp),
            isLoading = isBoosting,
            ramFreed = if (isBoosting) 0 else lastRamFreed,
            onClick = { viewModel.boostAndLaunch() }
        )

        // Quick Stats
        StatsGrid(
            modifier = Modifier.padding(horizontal = 16.dp),
            stats = stats
        )

        // Games Section
        GamesSection(
            games = games,
            selectedGame = selectedGame,
            onGameClick = { game ->
                viewModel.selectGame(game)
                onGameLaunch(game)
            },
            onAddGameClick = { /* Show add game dialog */ }
        )

        // Quick Actions
        QuickActionsRow(
            onOverlayClick = onOpenOverlay,
            onSettingsClick = onOpenSettings
        )
    }
}

@Composable
fun DashboardHeader(
    onOverlayClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "NEXUS BOOSTER",
                style = CyberpunkTypography.NeonTitle.copy(
                    fontSize = 24.sp,
                    letterSpacing = 3.sp
                )
            )
            Text(
                text = "SYSTEM OPTIMIZED",
                style = CyberpunkTypography.NeonLabel.copy(
                    color = CyberpunkColors.AccentGreen,
                    fontSize = 10.sp
                )
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeonOutlineButton(
                onClick = onOverlayClick,
                modifier = Modifier.width(48.dp).height(48.dp),
                borderColor = CyberpunkColors.SecondaryNeon,
                contentColor = CyberpunkColors.SecondaryNeon
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.PictureInPictureAlt,
                    contentDescription = "Overlay",
                    modifier = Modifier.size(24.dp)
                )
            }
            NeonOutlineButton(
                onClick = onSettingsClick,
                modifier = Modifier.width(48.dp).height(48.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                    contentDescription = "Settings",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun SystemGaugesRow(stats: SystemStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // RAM Gauge
        val ramUsedGb = String.format("%.1f", stats.ramUsed / 1_073_741_824.0)
        val ramTotalGb = String.format("%.1f", stats.ramTotal / 1_073_741_824.0)
        RamGauge(
            modifier = Modifier.weight(1f),
            usagePercent = stats.ramUsagePercent,
            usedGb = ramUsedGb,
            totalGb = ramTotalGb
        )

        // CPU Gauge
        CpuGauge(
            modifier = Modifier.weight(1f),
            loadPercent = stats.cpuLoadPercent,
            temperature = stats.cpuTemperature
        )

        // Temperature Gauge
        TempGauge(
            modifier = Modifier.weight(1f),
            temperature = stats.cpuTemperature,
            isThrottling = stats.isThrottling
        )

        // Ping Gauge
        PingGauge(
            modifier = Modifier.weight(1f),
            pingMs = stats.networkPing,
            packetLoss = stats.networkPacketLoss
        )
    }
}

@Composable
fun GamesSection(
    games: List<GameInfo>,
    selectedGame: GameInfo?,
    onGameClick: (GameInfo) -> Unit,
    onAddGameClick: () -> Unit
) {
    val displayGames = if (games.isEmpty()) emptyList() else games.take(6)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GAME LIBRARY",
                style = CyberpunkTypography.NeonLabel
            )
            NeonOutlineButton(
                onClick = onAddGameClick,
                modifier = Modifier.height(32.dp).padding(horizontal = 12.dp),
                borderColor = CyberpunkColors.AccentGreen,
                contentColor = CyberpunkColors.AccentGreen
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(text = "ADD", style = CyberpunkTypography.LabelSmall)
                }
            }
        }

        if (games.isEmpty()) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(CyberpunkShapes.CyberCard)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.VideogameAssetOff,
                            contentDescription = null,
                            tint = CyberpunkColors.TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NO GAMES DETECTED",
                            style = CyberpunkTypography.TitleMedium.copy(color = CyberpunkColors.TextMuted)
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap ADD to manually add games",
                            style = CyberpunkTypography.BodySmall.copy(color = CyberpunkColors.TextMuted)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayGames) { game ->
                    GameCard(
                        game = game,
                        isSelected = selectedGame?.packageName == game.packageName,
                        onClick = { onGameClick(game) }
                    )
                }

                // Add game card at the end if less than 6 games
                if (displayGames.size < 6) {
                    AddGameCard(onClick = onAddGameClick)
                }
            }
        }
    }
}

@Composable
fun QuickActionsRow(
    onOverlayClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NeonButton(
            onClick = onOverlayClick,
            modifier = Modifier.weight(1f)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.PictureInPictureAlt,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                Text(text = "OPEN OVERLAY", style = CyberpunkTypography.ButtonText)
            }
        }

        NeonButton(
            onClick = onSettingsClick,
            modifier = Modifier.weight(1f),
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
                    imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                Text(text = "SETTINGS", style = CyberpunkTypography.ButtonText)
            }
        }
    }
}

// Preview
@Composable
@Preview(showBackground = true)
fun DashboardScreenPreview() {
    CyberpunkTheme {
        DashboardScreen(
            viewModel = DashboardViewModel(
                getGamesUseCase = GetGamesUseCase(EmptyGameRepository()),
                boostAndLaunchUseCase = BoostAndLaunchUseCase(EmptyGameRepository(), EmptySystemStatsRepository()),
                optimizeRamUseCase = OptimizeRamUseCase(EmptySystemStatsRepository()),
                toggleGameModeUseCase = ToggleGameModeUseCase(EmptySystemStatsRepository())
            ),
            onGameLaunch = {},
            onOpenOverlay = {},
            onOpenSettings = {}
        )
    }
}

// Empty implementations for preview
class EmptyGameRepository : com.gamebooster.data.repository.GameRepository {
    override suspend fun insertGame(game: com.gamebooster.data.model.GameInfo) {}
    override suspend fun insertGames(games: List<com.gamebooster.data.model.GameInfo>) {}
    override suspend fun updateGame(game: com.gamebooster.data.model.GameInfo) {}
    override suspend fun deleteGame(packageName: String) {}
    override fun getAllGames() = kotlinx.coroutines.flow.flowOf(emptyList())
    override suspend fun getGame(packageName: String) = null
    override fun getFavoriteGames() = kotlinx.coroutines.flow.flowOf(emptyList())
    override fun getUserAddedGames() = kotlinx.coroutines.flow.flowOf(emptyList())
    override suspend fun updatePlayTime(packageName: String, timestamp: Long, duration: Long) {}
    override suspend fun setFavorite(packageName: String, isFavorite: Boolean) {}
}

class EmptySystemStatsRepository : com.gamebooster.data.repository.SystemStatsRepository {
    override suspend fun getCurrentStats() = com.gamebooster.data.model.SystemStats.empty()
    override fun observeStats() = kotlinx.coroutines.flow.flowOf(com.gamebooster.data.model.SystemStats.empty())
    override suspend fun optimizeRam() = 0L
    override suspend fun requestGameMode(packageName: String, mode: Int) = false
    override suspend fun getFps() = 0
    override suspend fun startPingMonitor(target: String) {}
    override suspend fun stopPingMonitor() {}
    override fun observePing() = kotlinx.coroutines.flow.flowOf(0)
    override suspend fun switchDns(dns: com.gamebooster.data.repository.SystemStatsRepository.DnsProvider) = false
    override suspend fun setDoNotDisturb(enabled: Boolean) = false
    override suspend fun setBrightnessLock(enabled: Boolean, level: Int) = false
    override suspend fun setMistouchPrevention(enabled: Boolean) = false
}
