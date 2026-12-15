package com.gamebooster.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamebooster.data.model.QuickApp
import com.gamebooster.domain.model.Result
import com.gamebooster.domain.usecase.ManageQuickAppsUseCase
import com.gamebooster.domain.usecase.NetworkFirewallUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val manageQuickAppsUseCase: ManageQuickAppsUseCase,
    private val networkFirewallUseCase: NetworkFirewallUseCase
) : ViewModel() {

    private val _quickApps = MutableStateFlow<List<QuickApp>>(emptyList())
    val quickApps: StateFlow<List<QuickApp>> = _quickApps

    private val _dndEnabled = MutableStateFlow(false)
    val dndEnabled: StateFlow<Boolean> = _dndEnabled

    private val _brightnessLockEnabled = MutableStateFlow(false)
    val brightnessLockEnabled: StateFlow<Boolean> = _brightnessLockEnabled

    private val _mistouchPreventionEnabled = MutableStateFlow(false)
    val mistouchPreventionEnabled: StateFlow<Boolean> = _mistouchPreventionEnabled

    private val _autoBoostEnabled = MutableStateFlow(true)
    val autoBoostEnabled: StateFlow<Boolean> = _autoBoostEnabled

    private val _vpnEnabled = MutableStateFlow(false)
    val vpnEnabled: StateFlow<Boolean> = _vpnEnabled

    private val _selectedDns = MutableStateFlow(0) // Index of DNS provider
    val selectedDns: StateFlow<Int> = _selectedDns

    init {
        loadQuickApps()
        loadSettings()
    }

    private fun loadQuickApps() {
        viewModelScope.launch {
            manageQuickAppsUseCase.getAllQuickApps().collect { result ->
                result.onSuccess { apps ->
                    _quickApps.value = apps
                }
            }
        }
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val dndRes = manageQuickAppsUseCase.getBoolean("dnd_enabled")
            if (dndRes is Result.Success) _dndEnabled.value = dndRes.data
            val brightRes = manageQuickAppsUseCase.getBoolean("brightness_lock_enabled")
            if (brightRes is Result.Success) _brightnessLockEnabled.value = brightRes.data
            val mistouchRes = manageQuickAppsUseCase.getBoolean("mistouch_prevention_enabled")
            if (mistouchRes is Result.Success) _mistouchPreventionEnabled.value = mistouchRes.data
            val autoRes = manageQuickAppsUseCase.getBoolean("auto_boost_enabled")
            if (autoRes is Result.Success) _autoBoostEnabled.value = autoRes.data
            val dnsRes = manageQuickAppsUseCase.getString("selected_dns")
            if (dnsRes is Result.Success) _selectedDns.value = dnsRes.data?.toIntOrNull() ?: 0
        }
    }
    }

    fun setQuickApp(slotIndex: Int, packageName: String, label: String, iconUrl: String?) {
        viewModelScope.launch {
            if (manageQuickAppsUseCase.setQuickApp(slotIndex, packageName, label, iconUrl) is Result.Success) {
                loadQuickApps()
            }
        }
    }

    fun clearQuickAppSlot(slotIndex: Int) {
        viewModelScope.launch {
            if (manageQuickAppsUseCase.clearQuickAppSlot(slotIndex) is Result.Success) {
                loadQuickApps()
            }
        }
    }

    fun toggleDnd(enabled: Boolean) {
        _dndEnabled.value = enabled
        viewModelScope.launch {
            manageQuickAppsUseCase.putBoolean("dnd_enabled", enabled)
        }
    }

    fun toggleBrightnessLock(enabled: Boolean) {
        _brightnessLockEnabled.value = enabled
        viewModelScope.launch {
            manageQuickAppsUseCase.putBoolean("brightness_lock_enabled", enabled)
        }
    }

    fun toggleMistouchPrevention(enabled: Boolean) {
        _mistouchPreventionEnabled.value = enabled
        viewModelScope.launch {
            manageQuickAppsUseCase.putBoolean("mistouch_prevention_enabled", enabled)
        }
    }

    fun toggleAutoBoost(enabled: Boolean) {
        _autoBoostEnabled.value = enabled
        viewModelScope.launch {
            manageQuickAppsUseCase.putBoolean("auto_boost_enabled", enabled)
        }
    }

    fun setSelectedDns(index: Int) {
        _selectedDns.value = index
        viewModelScope.launch {
            manageQuickAppsUseCase.putString("selected_dns", index.toString())
        }
    }

    fun toggleVpn(enabled: Boolean, gamePackage: String?) {
        _vpnEnabled.value = enabled
        viewModelScope.launch {
            networkFirewallUseCase(enabled, gamePackage)
        }
    }
}
}
