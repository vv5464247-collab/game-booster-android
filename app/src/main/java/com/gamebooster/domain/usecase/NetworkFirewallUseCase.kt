package com.gamebooster.domain.usecase

import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.gamebooster.data.repository.SystemStatsRepository
import com.gamebooster.domain.model.Result
import javax.inject.Inject

class NetworkFirewallUseCase @Inject constructor(
    private val context: Context
) {

    private var vpnIntent: Intent? = null

    operator fun invoke(enable: Boolean, gamePackage: String? = null): Result<Boolean> {
        return try {
            if (enable) {
                startVpnService(gamePackage)
            } else {
                stopVpnService()
            }
            Result.Success(true)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    private fun startVpnService(gamePackage: String?) {
        vpnIntent = VpnService.prepare(context)
        if (vpnIntent != null) {
            // Need to request permission via activity
            // This will be handled in the UI layer
        } else {
            // Permission already granted, start service
            val intent = Intent(context, com.gamebooster.service.NetworkFirewallVpnService::class.java)
            intent.putExtra("game_package", gamePackage)
            intent.putExtra("action", "START")
            context.startForegroundService(intent)
        }
    }

    private fun stopVpnService() {
        val intent = Intent(context, com.gamebooster.service.NetworkFirewallVpnService::class.java)
        intent.putExtra("action", "STOP")
        context.startForegroundService(intent)
    }

    fun getVpnPrepareIntent(): Intent? = vpnIntent

    suspend fun switchDns(provider: SystemStatsRepository.DnsProvider): Result<Boolean> {
        // This will communicate with the VPN service
        return Result.Success(false) // Placeholder
    }
}