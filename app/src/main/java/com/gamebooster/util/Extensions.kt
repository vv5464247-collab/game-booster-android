package com.gamebooster.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import com.gamebooster.data.model.QuickApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Context Extensions
fun Context.isOverlayPermissionGranted(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        return Settings.canDrawOverlays(this)
    }
    return true
}

fun Context.isUsageStatsPermissionGranted(): Boolean {
    val appOps = getSystemService(android.app.AppOpsManager::class.java)
    val mode = appOps.checkOpNoThrow(
        android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
        android.os.Process.myUid(),
        packageName
    )
    return mode == android.app.AppOpsManager.MODE_ALLOWED
}

fun Context.isWriteSettingsPermissionGranted(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        return Settings.System.canWrite(this)
    }
    return true
}

fun Context.isNotificationPolicyGranted(): Boolean {
    val notificationManager = getSystemService(android.app.NotificationManager::class.java)
    return notificationManager.isNotificationPolicyAccessGranted
}

fun Context.launchGame(packageName: String): Boolean {
    val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
    launchIntent?.let {
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(it)
        return true
    }
    return false
}

fun Context.launchAppInFreeform(
    packageName: String,
    bounds: Rect? = null,
    onFallback: (() -> Unit)? = null
) {
    val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
    launchIntent?.let {
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val options = ActivityOptionsCompat.makeBasic()
            bounds?.let { options.setLaunchBounds(it) }
            // Try freeform mode
            try {
                val windowingModeField = android.app.ActivityOptions::class.java.getDeclaredField("WINDOWING_MODE_FREEFORM")
                windowingModeField.isAccessible = true
                val freeformMode = windowingModeField.getInt(null)
                val method = android.app.ActivityOptions::class.java.getMethod("setWindowingMode", Int::class.java)
                method.invoke(options, freeformMode)
                startActivity(it, options.toBundle())
            } catch (e: Exception) {
                // Freeform not supported, fallback to normal launch
                startActivity(it)
                onFallback?.invoke()
            }
        } else {
            startActivity(it)
        }
    }
}

// View Extensions
fun View.dpToPx(dp: Float): Float = dp * resources.displayMetrics.density

fun View.getScreenRect(): Rect {
    val rect = Rect()
    getGlobalVisibleRect(rect)
    return rect
}

// Activity Extensions
fun Activity.requestOverlayPermission(resultContract: androidx.activity.result.ActivityResultLauncher<Intent>) {
    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
    resultContract.launch(intent)
}

fun Activity.requestUsageStatsPermission(resultContract: androidx.activity.result.ActivityResultLauncher<Intent>) {
    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    resultContract.launch(intent)
}

fun Activity.requestWriteSettingsPermission(resultContract: androidx.activity.result.ActivityResultLauncher<Intent>) {
    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName"))
    resultContract.launch(intent)
}

fun Activity.requestNotificationPolicyPermission(resultContract: androidx.activity.result.ActivityResultLauncher<Intent>) {
    val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    resultContract.launch(intent)
}

fun Activity.requestVpnPermission(requestCode: Int = 1001) {
    val intent = android.net.VpnService.prepare(this)
    if (intent != null) {
        startActivityForResult(intent, requestCode)
    }
}

// Coroutine Extensions
fun CoroutineScope.launchIO(block: suspend CoroutineScope.() -> Unit) {
    launch(Dispatchers.IO) { block() }
}

fun CoroutineScope.launchMain(block: suspend CoroutineScope.() -> Unit) {
    launch(Dispatchers.Main) { block() }
}

// String Extensions
fun String.toGamePackage(): String = this.lowercase()

fun Long.formatBytes(): String {
    return when {
        this >= 1_073_741_824 -> String.format("%.1f GB", this / 1_073_741_824.0)
        this >= 1_048_576 -> String.format("%.1f MB", this / 1_048_576.0)
        this >= 1024 -> String.format("%.1f KB", this / 1024.0)
        else -> "$this B"
    }
}

fun Long.formatDuration(): String {
    val hours = this / 3_600_000
    val minutes = (this % 3_600_000) / 60_000
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

// QuickApp Extensions
fun QuickApp.isValid(): Boolean = packageName.isNotBlank() && isEnabled

// System Stats Extensions
fun com.gamebooster.data.model.SystemStats.ramUsagePercent(): Float {
    return if (ramTotal > 0) (ramUsed.toFloat() / ramTotal * 100) else 0f
}

fun com.gamebooster.data.model.SystemStats.cpuLoadPercent(): Float = cpuLoad * 100

fun com.gamebooster.data.model.SystemStats.isThrottling(): Boolean = cpuTemperature > 45f

fun com.gamebooster.data.model.SystemStats.networkQuality(): NetworkQuality {
    return when {
        networkPing <= 0 -> NetworkQuality.UNKNOWN
        networkPing < 50 && networkPacketLoss == 0f -> NetworkQuality.EXCELLENT
        networkPing < 100 && networkPacketLoss < 1f -> NetworkQuality.GOOD
        networkPing < 200 && networkPacketLoss < 5f -> NetworkQuality.FAIR
        else -> NetworkQuality.POOR
    }
}

enum class NetworkQuality {
    EXCELLENT, GOOD, FAIR, POOR, UNKNOWN
}

// Haptic Feedback
@androidx.compose.runtime.Composable
fun androidx.compose.ui.hapticfeedback.HapticFeedback.performSuccess() {
    performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
}

@androidx.compose.runtime.Composable
fun androidx.compose.ui.hapticfeedback.HapticFeedback.performWarning() {
    performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
}

@androidx.compose.runtime.Composable
fun androidx.compose.ui.hapticfeedback.HapticFeedback.performError() {
    performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
}

@androidx.compose.runtime.Composable
fun androidx.compose.ui.hapticfeedback.HapticFeedback.performLongPress() {
    performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
}

@androidx.compose.runtime.Composable
fun androidx.compose.ui.hapticfeedback.HapticFeedback.performMedium() {
    performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
}
