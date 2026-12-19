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

        observeSystemStats()
    }

    private fun loadGames() {
        viewModelScope.launch {
                getGamesUseCase().collect { result ->
                    when (result) {
                        is com.gamebooster.domain.model.Result.Success -> {
                            _games.value = result.data
                        }
                        else -> {}
                    }
                }
                        else -> {}
                    }
                }
                        else -> {}
                    }
