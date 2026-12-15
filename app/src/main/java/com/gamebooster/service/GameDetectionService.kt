package com.gamebooster.service

import android.app.Service
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.annotation.RequiresApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

class GameDetectionService : Service() {

    private var usageStatsManager: UsageStatsManager? = null
    private var isRunning = false
    private val scope = CoroutineScope(Dispatchers.IO)
    private var lastForegroundPackage = ""
    private var gameLaunchListener: ((String) -> Unit)? = null

    override fun onCreate() {
        super.onCreate()
        usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        Timber.tag("GameDetection")
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            isRunning = true
            startDetectionLoop()
        }
        return START_STICKY
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private fun startDetectionLoop() {
        scope.launch {
            while (isRunning) {
                try {
                    detectForegroundGame()
                    delay(1000) // Check every second
                } catch (e: Exception) {
                    Timber.e(e, "Game detection error")
                    delay(5000)
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private fun detectForegroundGame() {
        val now = System.currentTimeMillis()
        val stats = usageStatsManager?.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            now - 10000,
            now
        )

        stats?.let { list ->
            var latestTime = 0L
            var foregroundPackage = ""

            for (usageStats in list) {
                if (usageStats.lastTimeUsed > latestTime) {
                    latestTime = usageStats.lastTimeUsed
                    foregroundPackage = usageStats.packageName
                }
            }

            if (foregroundPackage.isNotBlank() && foregroundPackage != lastForegroundPackage) {
                lastForegroundPackage = foregroundPackage

                if (isGamePackage(foregroundPackage)) {
                    Timber.i("Game detected: $foregroundPackage")
                    onGameLaunched(foregroundPackage)
                } else if (isGamePackage(lastForegroundPackage)) {
                    // Game was closed
                    Timber.i("Game closed: $lastForegroundPackage")
                    onGameClosed(lastForegroundPackage)
                }
            }
        }
    }

    private fun isGamePackage(packageName: String): Boolean {
        // Check if package is a known game
        val gameKeywords = listOf(
            "game", "pubg", "cod", "fortnite", "minecraft", "roblox",
            "freefire", "mlbb", "genshin", "honkai", "arknights",
            "fgo", "azur", "girls", "princess", "idol"
        )

        val packageLower = packageName.lowercase()
        return gameKeywords.any { packageLower.contains(it) } || isKnownGamePackage(packageName)
    }

    private fun isKnownGamePackage(packageName: String): Boolean {
        val knownGames = setOf(
            "com.tencent.ig",           // PUBG Mobile
            "com.pubg.imk",             // PUBG Mobile KR
            "com.dts.freefireth",       // Free Fire
            "com.dts.freefiremax",      // Free Fire Max
            "com.activision.callofduty.shooter", // COD Mobile
            "com.mojang.minecraftpe",   // Minecraft
            "com.roblox.client",        // Roblox
            "com.epicgames.fortnite",   // Fortnite
            "com.miHoYo.GenshinImpact", // Genshin Impact
            "com.miHoYo.hkrpg",         // Honkai Star Rail
            "com.YoStarEN.AzurLane",    // Azur Lane
            "com.YoStarEN.Arknights",   // Arknights
            "com.aniplex.fategrandorder", // FGO
            "jp.co.cygames.granbluefantasy", // Granblue
            "com.kurogame.gplay.arknights", // Arknights (alt)
            "com.levelinfinite.sgameGlobal", // CODM Global
            "com.garena.game.kgth",     // Free Fire TH
            "com.vng.pubgmobile",       // PUBG VN
            "com.tencent.tmgp.pubgmhd", // PUBG HD
            "com.mobile.legends",       // Mobile Legends
            "com.mtl.xgame",            // MLBB
            "com.supercell.clashofclans",
            "com.supercell.clashroyale",
            "com.supercell.brawlstars",
            "com.nianticlabs.pokemongo",
            "com.king.candycrushsaga"
        )
        return knownGames.contains(packageName)
    }

    private fun onGameLaunched(packageName: String) {
        // Notify listeners
        gameLaunchListener?.invoke(packageName)

        // Start floating overlay
        val intent = Intent(this, FloatingOverlayService::class.java)
        intent.action = "SHOW"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        // Start VPN firewall
        val vpnIntent = Intent(this, NetworkFirewallVpnService::class.java)
        vpnIntent.putExtra("action", "START")
        vpnIntent.putExtra("game_package", packageName)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(vpnIntent)
        } else {
            startService(vpnIntent)
        }
    }

    private fun onGameClosed(packageName: String) {
        // Hide floating overlay after delay
        val intent = Intent(this, FloatingOverlayService::class.java)
        intent.action = "HIDE"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        // Stop VPN firewall
        val vpnIntent = Intent(this, NetworkFirewallVpnService::class.java)
        vpnIntent.putExtra("action", "STOP")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(vpnIntent)
        } else {
            startService(vpnIntent)
        }
    }

    fun setGameLaunchListener(listener: (String) -> Unit) {
        gameLaunchListener = listener
    }

    override fun onDestroy() {
        isRunning = false
        kotlinx.coroutines.Job().cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}