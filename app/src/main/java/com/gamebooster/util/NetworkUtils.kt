package com.gamebooster.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkInfo
import android.net.NetworkRequest
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.channels.SocketChannel

object NetworkUtils {

    private val scope = CoroutineScope(Dispatchers.IO)

    fun isConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            return capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } else {
            val networkInfo = connectivityManager.activeNetworkInfo
            return networkInfo?.isConnected == true
        }
    }

    fun getNetworkType(context: Context): String {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            return when {
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "WiFi"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Mobile"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
                else -> "Unknown"
            }
        } else {
            val networkInfo = connectivityManager.activeNetworkInfo
            return when (networkInfo?.type) {
                ConnectivityManager.TYPE_WIFI -> "WiFi"
                ConnectivityManager.TYPE_MOBILE -> "Mobile"
                ConnectivityManager.TYPE_ETHERNET -> "Ethernet"
                else -> "Unknown"
            }
        }
    }

    fun measurePing(host: String = "8.8.8.8", port: Int = 53, timeoutMs: Int = 2000): Int {
        return try {
            val start = System.currentTimeMillis()
            val socket = SocketChannel.open()
            socket.configureBlocking(false)
            socket.connect(InetSocketAddress(host, port))

            val deadline = start + timeoutMs
            while (!socket.finishConnect() && System.currentTimeMillis() < deadline) {
                Thread.sleep(10)
            }

            if (socket.isConnected) {
                socket.close()
                (System.currentTimeMillis() - start).toInt()
            } else {
                socket.close()
                -1
            }
        } catch (e: Exception) {
            -1
        }
    }

    fun startPingMonitor(host: String = "8.8.8.8", intervalMs: Long = 2000): Channel<Int> {
        val channel = Channel<Int>(100)
        scope.launch {
            while (true) {
                val ping = measurePing(host)
                channel.trySend(ping)
                try { Thread.sleep(intervalMs) } catch (e: InterruptedException) { break }
            }
        }
        return channel
    }

    fun resolveHost(hostname: String): String? {
        return try {
            InetAddress.getByName(hostname).hostAddress
        } catch (e: Exception) {
            null
        }
    }

    fun getDnsServers(): List<String> {
        // This would read from system properties or VPN config
        return listOf("1.1.1.1", "8.8.8.8")
    }

    data class NetworkStats(
        val rxBytes: Long,
        val txBytes: Long,
        val rxPackets: Long,
        val txPackets: Long
    )

    fun getNetworkStats(): NetworkStats? {
        // Read from /proc/net/dev or TrafficStats
        return try {
            val reader = java.io.BufferedReader(java.io.FileReader("/proc/net/dev"))
            var rxBytes = 0L
            var txBytes = 0L
            var rxPackets = 0L
            var txPackets = 0L

            reader.readLine() // Skip header
            reader.readLine() // Skip header

            reader.forEachLine { line ->
                val parts = line.trim().split("\\s+".toRegex())
                if (parts.size >= 17) {
                    val iface = parts[0].replace(":", "")
                    if (iface != "lo") {
                        rxBytes += parts[1].toLong()
                        rxPackets += parts[2].toLong()
                        txBytes += parts[9].toLong()
                        txPackets += parts[10].toLong()
                    }
                }
            }
            reader.close()
            NetworkStats(rxBytes, txBytes, rxPackets, txPackets)
        } catch (e: Exception) {
            null
        }
    }
}