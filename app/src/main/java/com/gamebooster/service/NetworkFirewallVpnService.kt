package com.gamebooster.service

import android.app.Service
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.annotation.RequiresApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.nio.channels.DatagramChannel
import java.nio.channels.SelectionKey
import java.nio.channels.Selector
import java.nio.channels.SocketChannel
import timber.log.Timber

class NetworkFirewallVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var selector: Selector? = null
    private var isRunning = false
    private var gamePackage: String? = null
    private val packetChannel = Channel<ByteBuffer>(1000)
    private val scope = CoroutineScope(Dispatchers.IO)

    // DNS Servers
    private val cloudflareDns = InetAddress.getByName("1.1.1.1")
    private val googleDns = InetAddress.getByName("8.8.8.8")
    private var currentDns = cloudflareDns

    // Blocked packages (non-gaming apps)
    private var blockedPackages = mutableSetOf<String>()
    private var allowedPackages = mutableSetOf<String>()

    override fun onCreate() {
        super.onCreate()
        Timber.tag("NetworkFirewallVpn")
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.getStringExtra("action") ?: "START"
        gamePackage = intent?.getStringExtra("game_package")

        when (action) {
            "START" -> startVpn()
            "STOP" -> stopVpn()
            "UPDATE_DNS" -> updateDns(intent?.getStringExtra("dns_provider"))
            "UPDATE_PACKAGES" -> {
                blockedPackages = intent?.getStringArrayListExtra("blocked")?.toMutableSet() ?: mutableSetOf()
                allowedPackages = intent?.getStringArrayListExtra("allowed")?.toMutableSet() ?: mutableSetOf()
            }
        }

        return START_STICKY
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private fun startVpn() {
        if (isRunning) return

        try {
            val builder = Builder()
                .setSession("GameBooster Firewall")
                .addAddress("10.0.0.1", 24)
                .addDnsServer(currentDns.hostAddress)
                .addRoute("0.0.0.0", 0)

            // Block all non-gaming traffic by default
            if (gamePackage != null) {
                allowedPackages.add(gamePackage!!)
                // Add system packages that should always be allowed
                allowedPackages.add("com.android.systemui")
                allowedPackages.add("com.android.phone")
                allowedPackages.add("com.android.bluetooth")
            }

            vpnInterface = builder.establish()
            isRunning = true

            // Start packet processing loop
            startPacketProcessing()

            Timber.i("VPN Firewall started for game: $gamePackage")
        } catch (e: Exception) {
            Timber.e(e, "Failed to start VPN")
            stopSelf()
        }
    }

    private fun stopVpn() {
        isRunning = false
        try {
            selector?.close()
            vpnInterface?.close()
            vpnInterface = null
            Timber.i("VPN Firewall stopped")
        } catch (e: Exception) {
            Timber.e(e, "Error stopping VPN")
        }
        stopSelf()
    }

    private fun updateDns(provider: String?) {
        currentDns = when (provider) {
            "google" -> googleDns
            "quad9" -> InetAddress.getByName("9.9.9.9")
            "opendns" -> InetAddress.getByName("208.67.222.222")
            else -> cloudflareDns
        }
        Timber.i("DNS updated to: ${currentDns.hostAddress}")
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private fun startPacketProcessing() {
        val fileDescriptor = vpnInterface!!.fileDescriptor
        val inputStream = FileInputStream(fileDescriptor)
        val outputStream = FileOutputStream(fileDescriptor)

        selector = Selector.open()
        val channel = java.nio.channels.FileChannel.open(
            java.nio.file.Paths.get("/dev/null"),
            java.nio.file.StandardOpenOption.READ
        )

        scope.launch {
            val buffer = ByteBuffer.allocateDirect(32767)
            while (isRunning) {
                try {
                    val read = inputStream.read(buffer.array())
                    if (read > 0) {
                        buffer.limit(read)
                        processPacket(buffer, outputStream)
                        buffer.clear()
                    }
                } catch (e: Exception) {
                    if (isRunning) Timber.e(e, "Packet processing error")
                    break
                }
            }
        }
    }

    private fun processPacket(buffer: ByteBuffer, outputStream: FileOutputStream) {
        // Parse IP header
        val ipHeader = parseIpHeader(buffer)
        if (ipHeader == null) return

        // Check if packet belongs to blocked package
        val packageName = getPackageForUid(ipHeader.uid)
        if (packageName != null && shouldBlockPackage(packageName)) {
            // Drop packet - don't forward
            Timber.v("Blocked packet for package: $packageName")
            return
        }

        // Forward packet
        try {
            outputStream.write(buffer.array(), 0, buffer.limit())
            outputStream.flush()
        } catch (e: Exception) {
            Timber.e(e, "Failed to forward packet")
        }
    }

    private data class IpHeader(
        val version: Int,
        val protocol: Int,
        val sourceIp: String,
        val destIp: String,
        val sourcePort: Int,
        val destPort: Int,
        val uid: Int
    )

    private fun parseIpHeader(buffer: ByteBuffer): IpHeader? {
        // Simplified IP header parsing
        // In a real implementation, you'd parse the full IP/TCP/UDP headers
        // and use UID lookup via /proc/net/xt_qtaguid/ or similar
        return null // Placeholder
    }

    private fun getPackageForUid(uid: Int): String? {
        // Look up package name for UID
        // This would use PackageManager or /proc/net/xt_qtaguid/
        return null // Placeholder
    }

    private fun shouldBlockPackage(packageName: String): Boolean {
        // Allow if in allowed list
        if (allowedPackages.contains(packageName)) return false
        // Block if in blocked list
        if (blockedPackages.contains(packageName)) return true
        // Default: block unknown packages when game is active
        return gamePackage != null
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

// Companion object for DNS management
object DnsManager {
    const val CLOUDFLARE = "cloudflare"
    const val GOOGLE = "google"
    const val QUAD9 = "quad9"
    const val OPENDNS = "opendns"
    const val SYSTEM = "system"

    fun getDnsAddresses(provider: String): Pair<String, String> = when (provider) {
        CLOUDFLARE -> "1.1.1.1" to "1.0.0.1"
        GOOGLE -> "8.8.8.8" to "8.8.4.4"
        QUAD9 -> "9.9.9.9" to "149.112.112.112"
        OPENDNS -> "208.67.222.222" to "208.67.220.220"
        else -> "system" to "system"
    }
}