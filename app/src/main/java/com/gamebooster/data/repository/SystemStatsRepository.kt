package com.gamebooster.data.repository

import com.gamebooster.data.model.SystemStats
import kotlinx.coroutines.flow.Flow

interface SystemStatsRepository {

    suspend fun getCurrentStats(): SystemStats

    fun observeStats(): Flow<SystemStats>

    suspend fun optimizeRam(): Long // Returns bytes freed

    suspend fun requestGameMode(packageName: String, mode: Int): Boolean

    suspend fun getFps(): Int

    suspend fun startPingMonitor(target: String)

    suspend fun stopPingMonitor()

    fun observePing(): Flow<Int>

    suspend fun switchDns(dns: DnsProvider): Boolean

    enum class DnsProvider {
        CLOUDFLARE("1.1.1.1", "1.0.0.1"),
        GOOGLE("8.8.8.8", "8.8.4.4"),
        QUAD9("9.9.9.9", "149.112.112.112"),
        OPEN_DNS("208.67.222.222", "208.67.220.220"),
        SYSTEM("system", "system");

        val primary: String
        val secondary: String

        constructor(primary: String, secondary: String) {
            this.primary = primary
            this.secondary = secondary
        }
    }

    suspend fun setDoNotDisturb(enabled: Boolean): Boolean

    suspend fun setBrightnessLock(enabled: Boolean, level: Int): Boolean

    suspend fun setMistouchPrevention(enabled: Boolean): Boolean
}