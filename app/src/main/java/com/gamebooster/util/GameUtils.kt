package com.gamebooster.util

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.content.ContextCompat

object GameUtils {

    fun getInstalledGames(context: Context): List<GameInfo> {
        val packageManager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(intent, 0)

        val gameKeywords = setOf(
            "game", "pubg", "cod", "fortnite", "minecraft", "roblox",
            "freefire", "mlbb", "genshin", "honkai", "arknights",
            "fgo", "azur", "girls", "princess", "idol", "brawl",
            "clash", "pokemon", "candy", "crush", "saga", "legends"
        )

        val knownGamePackages = setOf(
            "com.tencent.ig", "com.pubg.imk", "com.dts.freefireth",
            "com.dts.freefiremax", "com.activision.callofduty.shooter",
            "com.mojang.minecraftpe", "com.roblox.client",
            "com.epicgames.fortnite", "com.miHoYo.GenshinImpact",
            "com.miHoYo.hkrpg", "com.YoStarEN.AzurLane",
            "com.YoStarEN.Arknights", "com.aniplex.fategrandorder",
            "jp.co.cygames.granbluefantasy", "com.kurogame.gplay.arknights",
            "com.levelinfinite.sgameGlobal", "com.garena.game.kgth",
            "com.vng.pubgmobile", "com.tencent.tmgp.pubgmhd",
            "com.mobile.legends", "com.mtl.xgame",
            "com.supercell.clashofclans", "com.supercell.clashroyale",
            "com.supercell.brawlstars", "com.nianticlabs.pokemongo",
            "com.king.candycrushsaga"
        )

        return apps.mapNotNull { resolveInfo ->
            val packageName = resolveInfo.activityInfo.packageName
            val label = resolveInfo.loadLabel(packageManager).toString()
            val icon = resolveInfo.loadIcon(packageManager)

            val isGame = knownGamePackages.contains(packageName) ||
                gameKeywords.any { packageName.lowercase().contains(it) } ||
                gameKeywords.any { label.lowercase().contains(it) }

            if (isGame) {
                GameInfo(
                    packageName = packageName,
                    label = label,
                    iconDrawable = icon
                )
            } else null
        }.distinctBy { it.packageName }.sortedBy { it.label }
    }

    fun launchGame(context: Context, packageName: String): Boolean {
        val packageManager = context.packageManager
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        launchIntent?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(it)
            return true
        }
        return false
    }

    fun getAppIcon(context: Context, packageName: String): Drawable? {
        return try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    fun getAppLabel(context: Context, packageName: String): String? {
        return try {
            context.packageManager.getApplicationLabel(
                context.packageManager.getApplicationInfo(packageName, 0)
            ).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    fun isGameRunning(context: Context, packageName: String): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val runningTasks = activityManager.getRunningTasks(1)
        return runningTasks.isNotEmpty() && runningTasks[0].topActivity?.packageName == packageName
    }

    data class GameInfo(
        val packageName: String,
        val label: String,
        val iconDrawable: Drawable? = null
    )
}