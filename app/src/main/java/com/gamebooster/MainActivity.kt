package com.gamebooster

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Surface
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltNavController
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.gamebooster.presentation.dashboard.DashboardScreen
import com.gamebooster.presentation.theme.CyberpunkTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestOverlayPermission = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Check if permission granted
        checkOverlayPermission()
    }

    private val requestUsageStatsPermission = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        checkUsageStatsPermission()
    }

    private val requestWriteSettingsPermission = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        checkWriteSettingsPermission()
    }

    private val requestNotificationPolicyPermission = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        checkNotificationPolicyPermission()
    }

    private val requestVpnPermission = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // VPN permission granted
            startVpnService()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CyberpunkTheme {
                Surface(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    color = com.gamebooster.presentation.theme.CyberpunkColors.Background
                ) {
                    val navController = hiltNavController()
                    NavHost(navController, startDestination = "dashboard") {
                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
                                onGameLaunch = { game -> launchGame(game) },
                                onOpenOverlay = { openOverlay() },
                                onOpenSettings = { navController.navigate("settings") }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                        composable("permissions") {
                            PermissionOnboardingScreen(
                                onComplete = { navController.navigate("dashboard") }
                            )
                        }
                    }
                }
            }
        }

        // Check all permissions on startup
        checkAllPermissions()
    }

    private fun checkAllPermissions() {
        val missingPermissions = mutableListOf<String>()

        if (!checkOverlayPermission()) missingPermissions.add("overlay")
        if (!checkUsageStatsPermission()) missingPermissions.add("usage_stats")
        if (!checkWriteSettingsPermission()) missingPermissions.add("write_settings")
        if (!checkNotificationPolicyPermission()) missingPermissions.add("notification_policy")

        if (missingPermissions.isNotEmpty()) {
            // Navigate to permissions onboarding
            // For now, just request them sequentially
            requestMissingPermissions(missingPermissions)
        } else {
            // Start services
            startServices()
        }
    }

    private fun checkOverlayPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(this)
        }
        return true
    }

    private fun checkUsageStatsPermission(): Boolean {
        val appOps = getSystemService(android.app.AppOpsManager::class.java)
        val mode = appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            packageName
        )
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }

    private fun checkWriteSettingsPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.System.canWrite(this)
        }
        return true
    }

    private fun checkNotificationPolicyPermission(): Boolean {
        val notificationManager = getSystemService(android.app.NotificationManager::class.java)
        return notificationManager.isNotificationPolicyAccessGranted
    }

    private fun requestMissingPermissions(permissions: List<String>) {
        permissions.forEach { permission ->
            when (permission) {
                "overlay" -> requestOverlayPermission.launch(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                )
                "usage_stats" -> requestUsageStatsPermission.launch(
                    Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                )
                "write_settings" -> requestWriteSettingsPermission.launch(
                    Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName"))
                )
                "notification_policy" -> requestNotificationPolicyPermission.launch(
                    Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                )
            }
        }
    }

    private fun launchGame(game: com.gamebooster.data.model.GameInfo) {
        val launchIntent = packageManager.getLaunchIntentForPackage(game.packageName)
        launchIntent?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(it)
        }
    }

    private fun openOverlay() {
        val intent = Intent(this, com.gamebooster.service.FloatingOverlayService::class.java)
        intent.action = "TOGGLE"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun startServices() {
        // Start game detection service
        val gameDetectionIntent = Intent(this, com.gamebooster.service.GameDetectionService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(gameDetectionIntent)
        } else {
            startService(gameDetectionIntent)
        }

        // Start system monitor service
        val monitorIntent = Intent(this, com.gamebooster.service.SystemMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(monitorIntent)
        } else {
            startService(monitorIntent)
        }
    }

    private fun startVpnService() {
        val intent = Intent(this, com.gamebooster.service.NetworkFirewallVpnService::class.java)
        intent.putExtra("action", "START")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // Handle runtime permissions if needed
    }
}