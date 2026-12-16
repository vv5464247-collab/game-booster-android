package com.gamebooster.presentation.overlay

import com.gamebooster.domain.model.Result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamebooster.data.model.QuickApp
import com.gamebooster.data.model.SystemStats
import com.gamebooster.data.repository.SystemStatsRepository
import com.gamebooster.domain.usecase.ManageQuickAppsUseCase
import com.gamebooster.domain.usecase.NetworkFirewallUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OverlayViewModel @Inject constructor(
    private val systemStatsRepository: SystemStatsRepository,
    private val manageQuickAppsUseCase: ManageQuickAppsUseCase,
    private val networkFirewallUseCase: NetworkFirewallUseCase
) : ViewModel() {

    private val _systemStats = MutableStateFlow(SystemStats.empty())
    val systemStats: StateFlow<SystemStats> = _systemStats

    private val _quickApps = MutableStateFlow<List<QuickApp>>(emptyList())
    val quickApps: StateFlow<List<QuickApp>> = _quickApps

    private val _dndEnabled = MutableStateFlow(false)
    val dndEnabled: StateFlow<Boolean> = _dndEnabled

    private val _brightnessLockEnabled = MutableStateFlow(false)
    val brightnessLockEnabled: StateFlow<Boolean> = _brightnessLockEnabled

    private val _mistouchPreventionEnabled = MutableStateFlow(false)
    val mistouchPreventionEnabled: StateFlow<Boolean> = _mistouchPreventionEnabled

    private val _isBoosting = MutableStateFlow(false)
    val isBoosting: StateFlow<Boolean> = _isBoosting

    private val _vpnEnabled = MutableStateFlow(false)
    val vpnEnabled: StateFlow<Boolean> = _vpnEnabled

    init {
        observeStats()
        loadQuickApps()
    }

    private fun observeStats() {
        viewModelScope.launch {
            systemStatsRepository.observeStats().collect { stats ->
                _systemStats.value = stats
            }
        }

        viewModelScope.launch {
            systemStatsRepository.observePing().collect { ping ->
                _systemStats.value = _systemStats.value.copy(networkPing = ping)
            }
        }
    }

    private fun loadQuickApps() {
        viewModelScope.launch {
            manageQuickAppsUseCase.getAllQuickApps().collect { result ->
                if (result is Result.Success) {
                val apps = result.data
                    _quickApps.value = apps
                 }
            }
        }
    }

    fun quickBoost() {
        _isBoosting.value = true
        viewModelScope.launch {
            val result = systemStatsRepository.optimizeRam()
            // TODO: Use OptimizeRamUseCase
            try { Thread.sleep(1000) } catch (e: InterruptedException) {}
            _isBoosting.value = false
        }
    }

    fun toggleDnd() {
        val newValue = !_dndEnabled.value
        _dndEnabled.value = newValue
        viewModelScope.launch {
            systemStatsRepository.setDoNotDisturb(newValue)
        }
    }

    fun toggleBrightnessLock() {
        val newValue = !_brightnessLockEnabled.value
        _brightnessLockEnabled.value = newValue
        viewModelScope.launch {
            systemStatsRepository.setBrightnessLock(newValue, 200)
        }
    }

    fun toggleMistouchPrevention() {
        val newValue = !_mistouchPreventionEnabled.value
        _mistouchPreventionEnabled.value = newValue
        viewModelScope.launch {
            systemStatsRepository.setMistouchPrevention(newValue)
        }
    }

    fun launchQuickApp(app: QuickApp) {
        // Launch in freeform mode
        viewModelScope.launch {
            // This will be handled by the UI layer with proper context
        }
    }

    fun toggleVpn() {
        val newValue = !_vpnEnabled.value
        _vpnEnabled.value = newValue
        viewModelScope.launch {
            networkFirewallUseCase(newValue, null)
        }
    }

    fun takeScreenshot() {
        // Use MediaProjection for screenshot
    }

    fun startScreenRecord() {
        // Use MediaProjection for screen recording
    }
}