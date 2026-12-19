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
                when (result) {
                    is com.gamebooster.domain.model.Result.Success -> _games.value = result.data
                    else -> Unit
                }
            }
        }
    }

    private fun observeSystemStats() {
        viewModelScope.launch {
            optimizeRamUseCase.observeStats?.let { flow ->
                flow.collect { stats -> _systemStats.value = stats }
            }
        }
    }

    fun selectGame(game: GameInfo) {
        _selectedGame.value = game
    }

    fun toggleGameMode(enabled: Boolean) {
        viewModelScope.launch {
            toggleGameModeUseCase(enabled)
            _gameModeActive.value = enabled
        }
    }

    fun boostAndLaunch(game: GameInfo) {
        viewModelScope.launch {
            _isBoosting.value = true
            when (val result = boostAndLaunchUseCase(game)) {
                is com.gamebooster.domain.model.Result.Success -> _lastRamFreed.value = result.data
                else -> Unit
            }
            _isBoosting.value = false
        }
    }

    fun optimizeRam() {
        viewModelScope.launch {
            _isBoosting.value = true
            when (val result = optimizeRamUseCase()) {
                is com.gamebooster.domain.model.Result.Success -> _lastRamFreed.value = result.data
                else -> Unit
            }
            _isBoosting.value = false
        }
    }
}
