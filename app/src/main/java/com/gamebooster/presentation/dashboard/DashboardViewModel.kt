package com.gamebooster.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamebooster.data.model.GameInfo
import com.gamebooster.data.model.SystemStats
import com.gamebooster.domain.model.Result
import com.gamebooster.domain.usecase.BoostAndLaunchUseCase
import com.gamebooster.domain.usecase.GetGamesUseCase
import com.gamebooster.domain.usecase.OptimizeRamUseCase
import com.gamebooster.domain.usecase.ToggleGameModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getGamesUseCase: GetGamesUseCase,
    private val boostAndLaunchUseCase: BoostAndLaunchUseCase,
    private val optimizeRamUseCase: OptimizeRamUseCase,
    private val toggleGameModeUseCase: ToggleGameModeUseCase
) : ViewModel() {

    // UI State
    private val _games = MutableStateFlow<List<GameInfo>>(emptyList())
    val games: StateFlow<List<GameInfo>> = _games

    private val _systemStats = MutableStateFlow(SystemStats.empty())
    val systemStats: StateFlow<SystemStats> = _systemStats

    private val _isBoosting = MutableStateFlow(false)
    val isBoosting: StateFlow<Boolean> = _isBoosting

    private val _lastRamFreed = MutableStateFlow(0L)
    val lastRamFreed: StateFlow<Long> = _lastRamFreed

    private val _selectedGame = MutableStateFlow<GameInfo?>(null)
    val selectedGame: StateFlow<GameInfo?> = _selectedGame

    private val _gameModeActive = MutableStateFlow(false)
    val gameModeActive: StateFlow<Boolean> = _gameModeActive

    init {
        loadGames()
        observeSystemStats()
    }

    private fun loadGames() {
        viewModelScope.launch {
            getGamesUseCase().collect { result ->
                result.fold(onSuccess = { games ->
                    _games.value = games
                }, onFailure = { error ->
                    // Handle error
                }
            }
        }
    }

    private fun observeSystemStats() {
        // This would be connected to SystemStatsRepository
        // For now, using mock data
        viewModelScope.launch {
            while (true) {
                _systemStats.value = SystemStats(
                    ramTotal = 8_000_000_000L,
                    ramUsed = (4_000_000_000L + (Math.random() * 2_000_000_000)).toLong(),
                    ramFree = (4_000_000_000L - (Math.random() * 2_000_000_000)).toLong(),
                    cpuLoad = (0.2f + Math.random() * 0.6f).toFloat(),
                    cpuTemperature = (30f + Math.random() * 25f).toFloat(),
                    batteryLevel = (80 + Math.random() * 20).toInt(),
                    batteryTemperature = (30f + Math.random() * 10f).toFloat(),
                    networkPing = (20 + Math.random() * 80).toInt(),
                    networkPacketLoss = 0f,
                    fps = (55 + Math.random() * 10).toInt(),
                    isThrottling = false
                )
                try { Thread.sleep(1000) } catch (e: InterruptedException) { break }
            }
        }
    }

    fun selectGame(game: GameInfo) {
        _selectedGame.value = game
    }

    fun boostAndLaunch() {
        _selectedGame.value?.let { game ->
            _isBoosting.value = true
            viewModelScope.launch {
                val result = boostAndLaunchUseCase(game)
                result.fold(onSuccess = { launchResult ->
                    _lastRamFreed.value = launchResult.ramFreed
                    _gameModeActive.value = launchResult.gameModeActivated
                    // Launch the actual game here (handled in UI layer)
                }, onFailure = { error ->
                    // Handle error
                }.also {
                    _isBoosting.value = false
                }
            }
        }
    }

    fun quickBoost() {
        _isBoosting.value = true
        viewModelScope.launch {
            val result = optimizeRamUseCase()
            result.fold(onSuccess = { freed ->
                _lastRamFreed.value = freed
            }
            try { Thread.sleep(1500) } catch (e: InterruptedException) {}
            _isBoosting.value = false
        }
    }

    fun toggleGameMode(enable: Boolean) {
        _selectedGame.value?.let { game ->
            viewModelScope.launch {
                val result = toggleGameModeUseCase(game.packageName, enable)
                result.fold(
 onSuccess = { success ->
                    _gameModeActive.value = success && enable
                 },
 onFailure = { /* Handle error */ }
 )
        }
    }

    fun addGame(packageName: String, label: String) {
        val game = GameInfo.createFromPackage(packageName, label).copy(isUserAdded = true)
        viewModelScope.launch {
            getGamesUseCase.addGame(game)
        }
    }

    fun removeGame(packageName: String) {
        viewModelScope.launch {
            getGamesUseCase.removeGame(packageName)
        }
    }

    fun setFavorite(packageName: String, isFavorite: Boolean) {
        viewModelScope.launch {
            getGamesUseCase.setFavorite(packageName, isFavorite)
        }
    }

    fun updateSystemStats(stats: SystemStats) {
        _systemStats.value = stats
    }
}