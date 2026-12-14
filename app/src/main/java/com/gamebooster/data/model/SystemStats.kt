package com.gamebooster.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class SystemStats(
    val timestamp: Long = System.currentTimeMillis(),
    val ramTotal: Long = 0,
    val ramUsed: Long = 0,
    val ramFree: Long = 0,
    val cpuLoad: Float = 0f,
    val cpuTemperature: Float = 0f,
    val batteryLevel: Int = 0,
    val batteryTemperature: Float = 0f,
    val networkPing: Int = 0,
    val networkPacketLoss: Float = 0f,
    val fps: Int = 0,
    val isThrottling: Boolean = false
) {
    val ramUsagePercent: Float
        get() = if (ramTotal > 0) (ramUsed.toFloat() / ramTotal * 100) else 0f

    val cpuLoadPercent: Float
        get() = cpuLoad * 100

    companion object {
        fun empty(): SystemStats = SystemStats()
    }
}

@Entity(tableName = "system_stats_history")
data class SystemStatsHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val ramUsagePercent: Float = 0f,
    val cpuLoadPercent: Float = 0f,
    val cpuTemperature: Float = 0f,
    val batteryLevel: Int = 0,
    val networkPing: Int = 0,
    val fps: Int = 0
)