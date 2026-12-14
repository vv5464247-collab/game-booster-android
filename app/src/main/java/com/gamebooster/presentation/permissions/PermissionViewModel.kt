package com.gamebooster.presentation.permissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamebooster.domain.model.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PermissionViewModel @Inject constructor() : ViewModel() {

    private val _overlayPermission = MutableStateFlow(false)
    val overlayPermission: StateFlow<Boolean> = _overlayPermission

    private val _usageStatsPermission = MutableStateFlow(false)
    val usageStatsPermission: StateFlow<Boolean> = _usageStatsPermission

    private val _writeSettingsPermission = MutableStateFlow(false)
    val writeSettingsPermission: StateFlow<Boolean> = _writeSettingsPermission

    private val _notificationPolicyPermission = MutableStateFlow(false)
    val notificationPolicyPermission: StateFlow<Boolean> = _notificationPolicyPermission

    private val _vpnPermission = MutableStateFlow(false)
    val vpnPermission: StateFlow<Boolean> = _vpnPermission

    private val _currentStep = MutableStateFlow(0)
    val currentStep: StateFlow<Int> = _currentStep

    private val _allGranted = MutableStateFlow(false)
    val allGranted: StateFlow<Boolean> = _allGranted

    fun checkPermissions(context: android.content.Context) {
        viewModelScope.launch {
            _overlayPermission.value = checkOverlayPermission(context)
            _usageStatsPermission.value = checkUsageStatsPermission(context)
            _writeSettingsPermission.value = checkWriteSettingsPermission(context)
            _notificationPolicyPermission.value = checkNotificationPolicyPermission(context)
            updateAllGranted()
        }
    }

    private fun checkOverlayPermission(context: android.content.Context): Boolean {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            return android.provider.Settings.canDrawOverlays(context)
        }
        return true
    }

    private fun checkUsageStatsPermission(context: android.content.Context): Boolean {
        val appOps = context.getSystemService(android.app.AppOpsManager::class.java)
        val mode = appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }

    private fun checkWriteSettingsPermission(context: android.content.Context): Boolean {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            return android.provider.Settings.System.canWrite(context)
        }
        return true
    }

    private fun checkNotificationPolicyPermission(context: android.content.Context): Boolean {
        val notificationManager = context.getSystemService(android.app.NotificationManager::class.java)
        return notificationManager.isNotificationPolicyAccessGranted
    }

    private fun updateAllGranted() {
        _allGranted.value = _overlayPermission.value &&
            _usageStatsPermission.value &&
            _writeSettingsPermission.value &&
            _notificationPolicyPermission.value
    }

    fun nextStep() {
        _currentStep.value = (_currentStep.value + 1).coerceAtMost(3)
    }

    fun previousStep() {
        _currentStep.value = (_currentStep.value - 1).coerceAtLeast(0)
    }

    fun requestOverlayPermission(activity: android.app.Activity) {
        val intent = android.content.Intent(
            android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            android.net.Uri.parse("package:${activity.packageName}")
        )
        activity.startActivity(intent)
    }

    fun requestUsageStatsPermission(activity: android.app.Activity) {
        val intent = android.content.Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS)
        activity.startActivity(intent)
    }

    fun requestWriteSettingsPermission(activity: android.app.Activity) {
        val intent = android.content.Intent(
            android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS,
            android.net.Uri.parse("package:${activity.packageName}")
        )
        activity.startActivity(intent)
    }

    fun requestNotificationPolicyPermission(activity: android.app.Activity) {
        val intent = android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        activity.startActivity(intent)
    }

    fun requestVpnPermission(activity: android.app.Activity) {
        val intent = android.net.VpnService.prepare(activity)
        if (intent != null) {
            activity.startActivityForResult(intent, 1001)
        } else {
            _vpnPermission.value = true
        }
    }
}