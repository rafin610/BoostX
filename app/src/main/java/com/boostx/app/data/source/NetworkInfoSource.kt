package com.boostx.app.data.source

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.SystemClock
import com.boostx.app.domain.model.ConnectionTestResult
import com.boostx.app.domain.model.ConnectionType
import com.boostx.app.domain.model.LiveNetworkStats
import com.boostx.app.domain.model.PingResult
import com.boostx.app.domain.model.Profile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.net.ConnectException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@Singleton
class NetworkInfoSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    fun currentConnectionType(): ConnectionType {
        val cm = connectivityManager ?: return ConnectionType.OFFLINE
        val network = cm.activeNetwork ?: return ConnectionType.OFFLINE
        val capabilities = cm.getNetworkCapabilities(network) ?: return ConnectionType.OFFLINE
        return capabilitiesToType(capabilities)
    }

    fun observeConnectionType(): Flow<ConnectionType> = callbackFlow {
        val cm = connectivityManager
        if (cm == null) {
            trySend(ConnectionType.OFFLINE)
            awaitClose { }
            return@callbackFlow
        }

        trySend(currentConnectionType())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(currentConnectionType())
            }

            override fun onLost(network: Network) {
                trySend(currentConnectionType())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) {
                trySend(capabilitiesToType(networkCapabilities))
            }
        }

        val registered = runCatching {
            cm.registerDefaultNetworkCallback(callback)
        }.isSuccess

        awaitClose {
            if (registered) {
                runCatching { cm.unregisterNetworkCallback(callback) }
            }
        }
    }.distinctUntilChanged()

    suspend fun measurePing(
        host: String,
        timeoutMs: Int = 2_000,
    ): PingResult = withContext(Dispatchers.IO) {
        val trimmed = host.trim().ifEmpty { Profile.DEFAULT_PING_HOST }
        if (currentConnectionType() == ConnectionType.OFFLINE) {
            return@withContext PingResult(
                host = trimmed,
                latencyMs = null,
                errorMessage = "Device is offline. Connect to Wi-Fi or mobile data.",
            )
        }

        val (hostname, explicitPort) = parseHostAndPort(trimmed)
        val portsToTry = if (explicitPort != null) listOf(explicitPort) else listOf(443, 53, 80)

        val address = try {
            InetAddress.getByName(hostname)
        } catch (_: UnknownHostException) {
            return@withContext PingResult(
                host = trimmed,
                latencyMs = null,
                errorMessage = "Could not find server \"$hostname\". Check the address.",
            )
        } catch (_: SecurityException) {
            return@withContext PingResult(
                host = trimmed,
                latencyMs = null,
                errorMessage = "Network access was blocked by the system.",
            )
        }

        var lastError = "Connection timed out."
        for (port in portsToTry) {
            val socket = Socket()
            try {
                val startNs = SystemClock.elapsedRealtimeNanos()
                socket.connect(InetSocketAddress(address, port), timeoutMs)
                val elapsedMs = ((SystemClock.elapsedRealtimeNanos() - startNs) / 1_000_000.0)
                    .roundToInt()
                    .coerceAtLeast(1)
                return@withContext PingResult(
                    host = trimmed,
                    latencyMs = elapsedMs,
                    errorMessage = null,
                )
            } catch (_: SocketTimeoutException) {
                lastError = "Timed out waiting for $trimmed."
                break
            } catch (_: ConnectException) {
                lastError = "$trimmed refused the connection."
            } catch (e: Exception) {
                lastError = e.localizedMessage ?: "Connection check failed."
            } finally {
                runCatching { socket.close() }
            }
        }

        PingResult(
            host = trimmed,
            latencyMs = null,
            errorMessage = lastError,
        )
    }

    suspend fun runConnectionTest(
        host: String,
        samples: Int = 5,
    ): ConnectionTestResult = withContext(Dispatchers.IO) {
        val totalSamples = samples.coerceIn(1, 10)
        val trimmed = host.trim().ifEmpty { Profile.DEFAULT_PING_HOST }
        val rtts = mutableListOf<Int>()
        var lastError: String? = null

        for (index in 0 until totalSamples) {
            val result = measurePing(trimmed)
            if (result.latencyMs != null) {
                rtts += result.latencyMs
            } else {
                lastError = result.errorMessage
            }
            if (index < totalSamples - 1) {
                delay(120L)
            }
        }

        val failed = totalSamples - rtts.size
        val packetLoss = ((failed * 100f) / totalSamples).roundToInt().coerceIn(0, 100)

        ConnectionTestResult(
            host = trimmed,
            avgLatencyMs = rtts.takeIf { it.isNotEmpty() }?.average()?.roundToInt(),
            minLatencyMs = rtts.minOrNull(),
            maxLatencyMs = rtts.maxOrNull(),
            jitterMs = calculateJitter(rtts),
            packetLossPercent = packetLoss,
            samplesSucceeded = rtts.size,
            totalSamples = totalSamples,
            errorMessage = if (rtts.isEmpty()) lastError else null,
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeLiveNetwork(
        hostFlow: Flow<String>,
        intervalMs: Long = 3_000L,
    ): Flow<LiveNetworkStats> = combine(
        observeConnectionType(),
        hostFlow.distinctUntilChanged(),
    ) { connectionType, host ->
        connectionType to host.trim().ifEmpty { Profile.DEFAULT_PING_HOST }
    }.flatMapLatest { (connectionType, host) ->
        if (connectionType == ConnectionType.OFFLINE) {
            flowOf(
                LiveNetworkStats(
                    connectionType = ConnectionType.OFFLINE,
                    host = host,
                    pingMs = null,
                    jitterMs = null,
                    errorMessage = "Device is offline.",
                ),
            )
        } else {
            flow {
                val recentSamples = ArrayDeque<Int>(MAX_JITTER_WINDOW)
                while (currentCoroutineContext().isActive) {
                    val result = measurePing(host)
                    if (result.latencyMs != null) {
                        if (recentSamples.size >= MAX_JITTER_WINDOW) {
                            recentSamples.removeFirst()
                        }
                        recentSamples.addLast(result.latencyMs)
                    }
                    emit(
                        LiveNetworkStats(
                            connectionType = currentConnectionType(),
                            host = host,
                            pingMs = result.latencyMs,
                            jitterMs = calculateJitter(recentSamples.toList()),
                            errorMessage = result.errorMessage,
                        ),
                    )
                    delay(intervalMs)
                }
            }
        }
    }

    private fun capabilitiesToType(capabilities: NetworkCapabilities): ConnectionType {
        if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            return ConnectionType.OFFLINE
        }
        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> ConnectionType.WIFI
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> ConnectionType.MOBILE
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionType.ETHERNET
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> ConnectionType.VPN
            else -> ConnectionType.OFFLINE
        }
    }

    private fun parseHostAndPort(raw: String): Pair<String, Int?> {
        if (raw.startsWith("[")) {
            val endBracket = raw.indexOf(']')
            if (endBracket > 1) {
                val host = raw.substring(1, endBracket)
                val portPart = raw.substring(endBracket + 1)
                val port = portPart.removePrefix(":").toIntOrNull()?.takeIf { it in 1..65535 }
                return host to port
            }
        }
        val colonCount = raw.count { it == ':' }
        if (colonCount == 1) {
            val idx = raw.indexOf(':')
            val host = raw.substring(0, idx)
            val port = raw.substring(idx + 1).toIntOrNull()?.takeIf { it in 1..65535 }
            if (port != null && host.isNotEmpty()) {
                return host to port
            }
        }
        return raw to null
    }

    private fun calculateJitter(samples: List<Int>): Int? {
        if (samples.size < 2) return null
        var deltaSum = 0
        for (i in 1 until samples.size) {
            deltaSum += abs(samples[i] - samples[i - 1])
        }
        return (deltaSum.toFloat() / (samples.size - 1)).roundToInt()
    }

    private companion object {
        const val MAX_JITTER_WINDOW = 6
    }
}
