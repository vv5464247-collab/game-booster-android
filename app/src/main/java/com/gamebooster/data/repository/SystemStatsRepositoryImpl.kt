package com.gamebooster.data.repository

import android.app.ActivityManager
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.provider.Settings
import androidx.annotation.RequiresApi
import com.gamebooster.data.model.SystemStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.FileReader
import java.lang.management.ManagementFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemStatsRepositoryImpl @Inject constructor(
    private val context: Context
) : SystemStatsRepository {

    private val _stats = MutableStateFlow(SystemStats.empty())
    override fun observeStats() = _stats.asStateFlow()

    private val _pingChannel = Channel<Int>(capacity = 10)
    override fun observePing() = _pingChannel.receiveAsFlow()

    private var pingJob: kotlinx.coroutines.Job? = null
    private var statsJob: kotlinx.coroutines.Job? = null

    init {
        startMonitoring()
    }

    private fun startMonitoring() {
        statsJob = kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                val stats = collectSystemStats()
                _stats.value = stats
                try {
                    Thread.sleep(1000) // Update every second
                } catch (e: InterruptedException) {
                    break
                }
            }
        }
    }

    private fun collectSystemStats(): SystemStats {
        val ram = getRamInfo()
        val cpu = getCpuLoad()
        val temp = getCpuTemperature()
        val battery = getBatteryInfo()
        val ping = getCurrentPing()
        val fps = getCurrentFps()

        return SystemStats(
            timestamp = System.currentTimeMillis(),
            ramTotal = ram[0],
            ramUsed = ram[1],
            ramFree = ram[2],
            cpuLoad = cpu,
            cpuTemperature = temp,
            batteryLevel = battery[0],
            batteryTemperature = battery[1],
            networkPing = ping,
            fps = fps,
            isThrottling = temp > 45f // Throttling warning at 45°C
        )
    }

    private fun getRamInfo(): LongArray {
        val memInfo = ActivityManager.MemoryInfo()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.getMemoryInfo(memInfo)
        return longArrayOf(memInfo.totalMem, memInfo.totalMem - memInfo.availMem, memInfo.availMem)
    }

    private fun getCpuLoad(): Float {
        return try {
            val reader = BufferedReader(FileReader("/proc/stat"))
            val line = reader.readLine() ?: return 0f
            reader.close()
            val parts = line.split(" ").filter { it.isNotEmpty() }
            if (parts.size < 8) return 0f
            val user = parts[1].toLong()
            val nice = parts[2].toLong()
            val system = parts[3].toLong()
            val idle = parts[4].toLong()
            val iowait = parts[5].toLong()
            val irq = parts[6].toLong()
            val softirq = parts[7].toLong()
            val total = user + nice + system + idle + iowait + irq + softirq
            val nonIdle = user + nice + system + irq + softirq
            if (total == 0L) 0f else (nonIdle.toFloat() / total)
        } catch (e: Exception) {
            0f
        }
    }

    private fun getCpuTemperature(): Float {
        return try {
            val thermalFiles = listOf(
                "/sys/class/thermal/thermal_zone0/temp",
                "/sys/class/thermal/thermal_zone1/temp",
                "/sys/devices/virtual/thermal/thermal_zone0/temp"
            )
            for (file in thermalFiles) {
                val reader = BufferedReader(FileReader(file))
                val temp = reader.readLine()?.toLongOrNull()
                reader.close()
                temp?.let { return it / 1000f } // Convert from millidegrees
            }
            0f
        } catch (e: Exception) {
            0f
        }
    }

    private fun getBatteryInfo(): IntArray {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra("level", 0) ?: 0
        val scale = intent?.getIntExtra("scale", 100) ?: 100
        val temp = intent?.getIntExtra("temperature", 0) ?: 0
        val percent = (level * 100) / scale
        return intArrayOf(percent, temp / 10) // Temperature in tenths of degree
    }

    private fun getCurrentPing(): Int {
        // This would be updated by the ping monitor
        return 0
    }

    private fun getCurrentFps(): Int {
        // This would be updated by GameManager frame callbacks
        return 0
    }

    override suspend fun getCurrentStats(): SystemStats = _stats.value

    override suspend fun optimizeRam(): Long {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val beforeMem = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }.availMem

        // Kill background processes (non-essential)
        val runningApps = activityManager.getRunningAppProcesses() ?: emptyList()
        val killedCount = runningApps.count { proc ->
            // Don't kill system processes or our own app
            if (proc.importance >= ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE) {
                activityManager.killBackgroundProcesses(proc.processName)
                true
            } else false
        }

        val afterMem = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }.availMem
        return (afterMem - beforeMem).coerceAtLeast(0)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    override suspend fun requestGameMode(packageName: String, mode: Int): Boolean {
        return try {
            val gameManager = context.getSystemService(android.content.pm.GameManager::class.java)
            gameManager?.requestGameMode(packageName, mode) == android.content.pm.GameManager.REQUEST_GAME_MODE_SUCCESS
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getFps(): Int = _stats.value.fps

    override suspend fun startPingMonitor(target: String) {
        pingJob = kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                val ping = measurePing(target)
                _pingChannel.trySend(ping)
                try {
                    Thread.sleep(2000)
                } catch (e: InterruptedException) {
                    break
                }
            }
        }
    }

    override suspend fun stopPingMonitor() {
        pingJob?.cancel()
        pingJob = null
    }

    private fun measurePing(host: String): Int {
        return try {
            val start = System.currentTimeMillis()
            val process = Runtime.getRuntime().exec("ping -c 1 -W 2 $host")
            process.waitFor()
            val end = System.currentTimeMillis()
            if (process.exitValue() == 0) (end - start).toInt() else -1
        } catch (e: Exception) {
            -1
        }
    }

    override suspend fun switchDns(dns: DnsProvider): Boolean {
        // DNS switching requires VPN service or root
        // This will be implemented in NetworkFirewallVpnService
        return false
    }

    override suspend fun setDoNotDisturb(enabled: Boolean): Boolean {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val policy = notificationManager.notificationPolicy
            if (enabled) {
                notificationManager.setNotificationPolicy(
                    policy.copy(priorityCategories = android.app.NotificationManager.PRIORITY_CATEGORY_ALARMS)
                )
            } else {
                notificationManager.setNotificationPolicy(
                    policy.copy(priorityCategories = android.app.NotificationManager.PRIORITY_CATEGORY_ALL)
                )
            }
            true
        } else false
    }

    override suspend fun setBrightnessLock(enabled: Boolean, level: Int): Boolean {
        return if (Settings.System.canWrite(context)) {
            if (enabled) {
                Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
                Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, level.coerceIn(0, 255))
            } else {
                Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC)
            }
            true
        } else false
    }

    override suspend fun setMistouchPrevention(enabled: Boolean): Boolean {
        // Mistouch prevention typically requires OEM-specific APIs or root
        // Can use WindowManager flags for basic prevention
        return false
    }

    fun stop() {
        statsJob?.cancel()
        pingJob?.cancel()
    }
}