package com.gamebooster.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

object PermissionUtils {

    fun checkOverlayPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(context)
        }
        return true
    }

    fun requestOverlayPermission(activity: Activity) {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${activity.packageName}"))
        activity.startActivity(intent)
    }

    fun checkUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(android.app.AppOpsManager::class.java)
        val mode = appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }

    fun requestUsageStatsPermission(activity: Activity) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        activity.startActivity(intent)
    }

    fun checkWriteSettingsPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.System.canWrite(context)
        }
        return true
    }

    fun requestWriteSettingsPermission(activity: Activity) {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${activity.packageName}"))
        activity.startActivity(intent)
    }

    fun checkNotificationPolicyPermission(context: Context): Boolean {
        val notificationManager = context.getSystemService(android.app.NotificationManager::class.java)
        return notificationManager.isNotificationPolicyAccessGranted
    }

    fun requestNotificationPolicyPermission(activity: Activity) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        activity.startActivity(intent)
    }

    fun checkVpnPermission(context: Context): Boolean {
        // VPN permission is handled via VpnService.prepare()
        return true
    }

    fun requestVpnPermission(activity: Activity, requestCode: Int) {
        val intent = android.net.VpnService.prepare(activity)
        if (intent != null) {
            activity.startActivityForResult(intent, requestCode)
        }
    }

    fun areAllPermissionsGranted(context: Context): Boolean {
        return checkOverlayPermission(context) &&
            checkUsageStatsPermission(context) &&
            checkWriteSettingsPermission(context) &&
            checkNotificationPolicyPermission(context)
    }

    data class PermissionStatus(
        val overlay: Boolean,
        val usageStats: Boolean,
        val writeSettings: Boolean,
        val notificationPolicy: Boolean,
        val vpn: Boolean
    )

    fun getPermissionStatus(context: Context): PermissionStatus {
        return PermissionStatus(
            overlay = checkOverlayPermission(context),
            usageStats = checkUsageStatsPermission(context),
            writeSettings = checkWriteSettingsPermission(context),
            notificationPolicy = checkNotificationPolicyPermission(context),
            vpn = true // VPN checked separately
        )
    }
}