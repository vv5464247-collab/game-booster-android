package com.gamebooster.service

import android.app.ActivityManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.annotation.RequiresApi
import com.gamebooster.data.model.SystemStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.FileReader
import timber.log.Timber

class SystemMonitorService : Service() {

    private var activityManager: ActivityManager? = null
    private var powerManager: PowerManager? = null
    private var isRunning = false
    private val scope = CoroutineScope(Dispatchers.IO)
    private val statsChannel = Channel<SystemStats>(100)

    override fun onCreate() {
        super.onCreate()
        activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        Timber.tag("SystemMonitor")
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            isRunning = true
            startMonitoring()
        }
        return START_STICKY
    }

    private fun startMonitoring() {
        scope.launch {
            while (isRunning) {
                try {
                    val stats = collectStats()
                    statsChannel.trySend(stats)
                    delay(1000)
                } catch (e: Exception) {
                    Timber.e(e, "System monitoring error")
                    delay(5000)
                }
            }
        }
    }

    private fun collectStats(): SystemStats {
        val ram = getRamInfo()
        val cpu = getCpuLoad()
        val temp = getCpuTemperature()
        val battery = getBatteryInfo()

        return SystemStats(
            timestamp = System.currentTimeMillis(),
            ramTotal = ram[0],
            ramUsed = ram[1],
            ramFree = ram[2],
            cpuLoad = cpu,
            cpuTemperature = temp,
            batteryLevel = battery[0].toFloat(),
            batteryTemperature = battery[1].toFloat(),
            networkPing = 0, // Updated by ping monitor
            networkPacketLoss = 0f,
            fps = 0, // Updated by GameManager
            isThrottling = temp > 45f
        )
    }

    private fun getRamInfo(): LongArray {
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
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
                temp?.let { return it / 1000f }
            }
            0f
        } catch (e: Exception) {
            0f
        }
    }

    private fun getBatteryInfo(): IntArray {
        val intent = registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra("level", 0) ?: 0
        val scale = intent?.getIntExtra("scale", 100) ?: 100
        val temp = intent?.getIntExtra("temperature", 0) ?: 0
        val percent = (level * 100) / scale
        return intArrayOf(percent, temp / 10)
    }

    fun getStatsChannel(): Channel<SystemStats> = statsChannel

    override fun onDestroy() {
        isRunning = false
        kotlinx.coroutines.Job().cancel()
        statsChannel.close()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}