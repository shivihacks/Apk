package com.example.system

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.abs
import kotlin.math.roundToInt

data class NetworkEndpoint(
    val id: String,
    val label: String,
    val host: String,
    val port: Int = 443,
    val note: String
)

data class NetworkStatusInfo(
    val isConnected: Boolean = false,
    val transportType: String = "Offline",
    val isMetered: Boolean = false,
    val isValidated: Boolean = false,
    val downstreamKbps: Int = 0,
    val upstreamKbps: Int = 0
)

data class PingSamplePoint(
    val index: Int,
    val latencyMs: Int?,
    val success: Boolean
)

data class LiveNetworkTestSummary(
    val endpointLabel: String,
    val host: String,
    val minPingMs: Int,
    val avgPingMs: Int,
    val maxPingMs: Int,
    val jitterMs: Int,
    val packetLossPercent: Int,
    val samplesSent: Int,
    val stabilityGrade: String
)

class NetworkMonitor(context: Context) {
    private val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _status = MutableStateFlow(readCurrentStatus())
    val status: StateFlow<NetworkStatusInfo> = _status.asStateFlow()

    private var registered = false

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _status.value = readCurrentStatus()
        }

        override fun onLost(network: Network) {
            _status.value = readCurrentStatus()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            _status.value = readCurrentStatus()
        }
    }

    fun startObserving() {
        if (registered || cm == null) return
        try {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(req, callback)
            registered = true
            _status.value = readCurrentStatus()
        } catch (_: Exception) {
        }
    }

    fun stopObserving() {
        if (!registered || cm == null) return
        try {
            cm.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
        } finally {
            registered = false
        }
    }

    fun readCurrentStatus(): NetworkStatusInfo {
        val manager = cm ?: return NetworkStatusInfo()
        return try {
            val active = manager.activeNetwork ?: return NetworkStatusInfo()
            val caps = manager.getNetworkCapabilities(active) ?: return NetworkStatusInfo()
            val transport = when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                else -> "Other"
            }
            val connected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            val metered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            NetworkStatusInfo(
                isConnected = connected,
                transportType = transport,
                isMetered = metered,
                isValidated = validated,
                downstreamKbps = caps.linkDownstreamBandwidthKbps.coerceAtLeast(0),
                upstreamKbps = caps.linkUpstreamBandwidthKbps.coerceAtLeast(0)
            )
        } catch (_: Exception) {
            NetworkStatusInfo()
        }
    }

    suspend fun runPingTest(
        endpoint: NetworkEndpoint,
        sampleCount: Int = 8,
        onSample: (PingSamplePoint) -> Unit
    ): LiveNetworkTestSummary = withContext(Dispatchers.IO) {
        val latencies = mutableListOf<Int>()
        var failures = 0

        for (i in 1..sampleCount) {
            val rtt = measureTcpConnectMs(endpoint.host, endpoint.port, timeoutMs = 1500)
            if (rtt != null) {
                latencies.add(rtt)
                onSample(PingSamplePoint(i, rtt, true))
            } else {
                failures++
                onSample(PingSamplePoint(i, null, false))
            }
            if (i < sampleCount) delay(160)
        }

        val lossPct = ((failures * 100f) / sampleCount).roundToInt().coerceIn(0, 100)
        val minPing = latencies.minOrNull() ?: 0
        val maxPing = latencies.maxOrNull() ?: 0
        val avgPing = if (latencies.isNotEmpty()) latencies.average().roundToInt() else 0

        // Compute mean absolute successive difference as jitter
        val jitter = if (latencies.size >= 2) {
            var diffSum = 0
            for (i in 1 until latencies.size) {
                diffSum += abs(latencies[i] - latencies[i - 1])
            }
            (diffSum.toFloat() / (latencies.size - 1)).roundToInt()
        } else 0

        val grade = when {
            latencies.isEmpty() || lossPct >= 50 -> "Unstable"
            avgPing <= 45 && jitter <= 12 && lossPct == 0 -> "Pro Smooth"
            avgPing <= 85 && jitter <= 25 && lossPct <= 10 -> "Stable"
            avgPing <= 140 && lossPct <= 20 -> "Moderate"
            else -> "High Lag"
        }

        LiveNetworkTestSummary(
            endpointLabel = endpoint.label,
            host = endpoint.host,
            minPingMs = minPing,
            avgPingMs = avgPing,
            maxPingMs = maxPing,
            jitterMs = jitter,
            packetLossPercent = lossPct,
            samplesSent = sampleCount,
            stabilityGrade = grade
        )
    }

    private fun measureTcpConnectMs(host: String, port: Int, timeoutMs: Int): Int? {
        val socket = Socket()
        return try {
            val start = System.nanoTime()
            socket.connect(InetSocketAddress(host, port), timeoutMs)
            val end = System.nanoTime()
            ((end - start) / 1_000_000L).toInt().coerceAtLeast(1)
        } catch (_: Exception) {
            null
        } finally {
            try {
                socket.close()
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        val PUBLIC_ENDPOINTS = listOf(
            NetworkEndpoint("cf", "Cloudflare DNS", "1.1.1.1", 443, "Global Anycast"),
            NetworkEndpoint("gg", "Google DNS", "8.8.8.8", 443, "Global Anycast"),
            NetworkEndpoint("q9", "Quad9 DNS", "9.9.9.9", 443, "Low-Jitter Node"),
            NetworkEndpoint("dg", "Google Resolve", "dns.google", 443, "HTTPS Endpoint")
        )
    }
}
