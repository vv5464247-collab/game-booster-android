package com.gamebooster.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gamebooster.service.FloatingOverlayService
import com.gamebooster.service.GameDetectionService
import com.gamebooster.service.SystemMonitorService
import timber.log.Timber

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Timber.i("BootReceiver: $action")

        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == "com.htc.intent.action.QUICKBOOT_POWERON") {

            // Start services on boot
            startServices(context)
        }
    }

    private fun startServices(context: Context) {
        // Game Detection Service
        val gameDetectionIntent = Intent(context, GameDetectionService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(gameDetectionIntent)
        } else {
            context.startService(gameDetectionIntent)
        }

        // System Monitor Service
        val monitorIntent = Intent(context, SystemMonitorService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(monitorIntent)
        } else {
            context.startService(monitorIntent)
        }

        // Floating Overlay Service (optional - start when game detected)
        // val overlayIntent = Intent(context, FloatingOverlayService::class.java)
        // context.startService(overlayIntent)
    }
}