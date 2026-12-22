package com.example.net

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.UUID

data class PeerIdentity(
    val name: String,
    val countryCode: String
)

sealed class P2pStatus {
    data object Idle : P2pStatus()
    data class Searching(val elapsedSeconds: Int) : P2pStatus()
    data class Connected(val isHost: Boolean, val peerIdentity: PeerIdentity) : P2pStatus()
    data class Disconnected(val reason: String) : P2pStatus()
    data class Error(val message: String) : P2pStatus()
}

class PeerMatchmakingManager(context: Context) {
    private val appContext = context.applicationContext
    private val nsdManager = appContext.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val nodeId = UUID.randomUUID().toString().take(8)
    private var myIdentity = PeerIdentity(name = "Player", countryCode = "UN")
    private var serverSocket: ServerSocket? = null
    private var activeSocket: Socket? = null
    private var writer: BufferedWriter? = null
    private var multicastLock: WifiManager.MulticastLock? = null

    private var timerJob: Job? = null
    private var acceptJob: Job? = null
    private var udpListenJob: Job? = null
    private var udpBroadcastJob: Job? = null
    private var readJob: Job? = null

    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private var isRegistered = false
    private var isDiscovering = false
    private var connectedFlag = false

    private val _status = MutableStateFlow<P2pStatus>(P2pStatus.Idle)
    val status: StateFlow<P2pStatus> = _status.asStateFlow()

    var onMoveReceived: ((String) -> Unit)? = null
    var onResignReceived: (() -> Unit)? = null
    var onColorAssigned: ((Boolean, PeerIdentity) -> Unit)? = null
    var onPeerIdentityUpdated: ((PeerIdentity) -> Unit)? = null

    fun startAutoMatch(playerName: String, countryCode: String) {
        stop()
        connectedFlag = false
        myIdentity = PeerIdentity(
            name = playerName.trim().ifBlank { "Player" },
            countryCode = countryCode.trim().uppercase().ifBlank { "UN" }
        )
        acquireMulticastLock()
        val ss = runCatching { ServerSocket(0).apply { reuseAddress = true } }.getOrElse {
            _status.value = P2pStatus.Error(it.message ?: "Socket error")
            return
        }
        serverSocket = ss
        val localPort = ss.localPort
        _status.value = P2pStatus.Searching(0)

        timerJob = scope.launch {
            var secs = 0
            while (!connectedFlag) {
                delay(1000)
                secs++
                if (!connectedFlag && _status.value is P2pStatus.Searching) {
                    _status.value = P2pStatus.Searching(secs)
                }
            }
        }
        acceptJob = scope.launch {
            try {
                val client = ss.accept()
                if (!connectedFlag) onSocketEstablished(client, true) else client.close()
            } catch (_: Exception) {
            }
        }
        registerNsdService(localPort)
        startNsdDiscovery()
        startUdpDiscovery(localPort)
    }

    private fun registerNsdService(port: Int) {
        val mgr = nsdManager ?: return
        val info = NsdServiceInfo().apply {
            serviceName = "BotMat-$nodeId"
            serviceType = SERVICE_TYPE
            setPort(port)
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(serviceInfo: NsdServiceInfo?) { isRegistered = true }
            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {}
            override fun onServiceUnregistered(serviceInfo: NsdServiceInfo?) { isRegistered = false }
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {}
        }
        registrationListener = listener
        runCatching { mgr.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener) }
    }

    private fun startNsdDiscovery() {
        val mgr = nsdManager ?: return
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String?) { isDiscovering = true }
            override fun onServiceFound(service: NsdServiceInfo) {
                if (connectedFlag || !service.serviceName.startsWith("BotMat-") || service.serviceName.endsWith(nodeId)) return
                if (nodeId > service.serviceName.removePrefix("BotMat-")) {
                    @Suppress("DEPRECATION")
                    runCatching {
                        mgr.resolveService(service, object : NsdManager.ResolveListener {
                            override fun onResolveFailed(si: NsdServiceInfo?, code: Int) {}
                            override fun onServiceResolved(si: NsdServiceInfo) {
                                if (!connectedFlag) si.host?.hostAddress?.let { tryConnectPeer(it, si.port) }
                            }
                        })
                    }
                }
            }
            override fun onServiceLost(service: NsdServiceInfo?) {}
            override fun onDiscoveryStopped(serviceType: String?) { isDiscovering = false }
            override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) {}
            override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) {}
        }
        discoveryListener = listener
        runCatching { mgr.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener) }
    }

    private fun startUdpDiscovery(tcpPort: Int) {
        udpListenJob = scope.launch {
            var socket: DatagramSocket? = null
            try {
                socket = DatagramSocket(null).apply { reuseAddress = true; bind(InetSocketAddress(DEFAULT_UDP_PORT)) }
                val buf = ByteArray(512)
                while (!connectedFlag) {
                    val packet = DatagramPacket(buf, buf.size)
                    socket.receive(packet)
                    val json = runCatching { JSONObject(String(packet.data, 0, packet.length, Charsets.UTF_8)) }.getOrNull() ?: continue
                    if (json.optString("app") != "botmat") continue
                    val peerId = json.optString("id")
                    val peerPort = json.optInt("port", -1)
                    if (peerId.isBlank() || peerId == nodeId || peerPort <= 0) continue
                    val peerIp = packet.address?.hostAddress ?: continue
                    if (nodeId > peerId && !connectedFlag) tryConnectPeer(peerIp, peerPort)
                }
            } catch (_: Exception) {
            } finally {
                runCatching { socket?.close() }
            }
        }
        udpBroadcastJob = scope.launch {
            var socket: DatagramSocket? = null
            try {
                socket = DatagramSocket().apply { broadcast = true }
                val payload = JSONObject()
                    .put("app", "botmat")
                    .put("id", nodeId)
                    .put("port", tcpPort)
                    .toString()
                    .toByteArray(Charsets.UTF_8)
                val bcastAddr = InetAddress.getByName("255.255.255.255")
                while (!connectedFlag) {
                    runCatching { socket.send(DatagramPacket(payload, payload.size, bcastAddr, DEFAULT_UDP_PORT)) }
                    delay(1800)
                }
            } catch (_: Exception) {
            } finally {
                runCatching { socket?.close() }
            }
        }
    }

    private fun tryConnectPeer(host: String, port: Int) {
        scope.launch {
            if (connectedFlag) return@launch
            runCatching {
                val sock = Socket()
                sock.connect(InetSocketAddress(host, port), 3500)
                if (!connectedFlag) onSocketEstablished(sock, false) else sock.close()
            }
        }
    }

    @Synchronized
    private fun onSocketEstablished(socket: Socket, isHost: Boolean) {
        if (connectedFlag) { runCatching { socket.close() }; return }
        connectedFlag = true
        activeSocket = socket
        writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))
        cleanupDiscoveryOnly()

        val initialPeer = PeerIdentity(name = "Opponent", countryCode = "UN")
        _status.value = P2pStatus.Connected(isHost, initialPeer)
        // Immediately exchange name & country flag (never exposing IP)
        sendPacket(
            JSONObject()
                .put("type", "hello")
                .put("name", myIdentity.name)
                .put("country", myIdentity.countryCode)
        )
        onColorAssigned?.invoke(isHost, initialPeer)

        readJob = scope.launch {
            try {
                val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
                while (true) {
                    val line = reader.readLine() ?: break
                    val json = runCatching { JSONObject(line) }.getOrNull() ?: continue
                    when (json.optString("type")) {
                        "hello" -> {
                            val peer = PeerIdentity(
                                name = json.optString("name", "Opponent").trim().ifBlank { "Opponent" },
                                countryCode = json.optString("country", "UN").trim().uppercase().ifBlank { "UN" }
                            )
                            _status.value = P2pStatus.Connected(isHost, peer)
                            onPeerIdentityUpdated?.invoke(peer)
                        }
                        "move" -> json.optString("uci").takeIf { it.isNotBlank() }?.let { onMoveReceived?.invoke(it) }
                        "resign" -> onResignReceived?.invoke()
                    }
                }
            } catch (_: Exception) {
            } finally {
                if (connectedFlag) {
                    connectedFlag = false
                    _status.value = P2pStatus.Disconnected("Peer disconnected")
                }
            }
        }
    }

    fun sendMove(uci: String) { scope.launch { sendPacket(JSONObject().put("type", "move").put("uci", uci)) } }
    fun sendResign() { scope.launch { sendPacket(JSONObject().put("type", "resign")) } }

    private fun sendPacket(json: JSONObject) {
        runCatching { writer?.apply { write(json.toString()); newLine(); flush() } }
    }

    private fun acquireMulticastLock() {
        runCatching { multicastLock = wifiManager?.createMulticastLock("botmat_p2p_lock")?.apply { setReferenceCounted(true); acquire() } }
    }

    private fun cleanupDiscoveryOnly() {
        timerJob?.cancel(); acceptJob?.cancel(); udpListenJob?.cancel(); udpBroadcastJob?.cancel()
        runCatching { serverSocket?.close() }; serverSocket = null
        val mgr = nsdManager ?: return
        if (isRegistered) { registrationListener?.let { runCatching { mgr.unregisterService(it) } }; isRegistered = false }
        if (isDiscovering) { discoveryListener?.let { runCatching { mgr.stopServiceDiscovery(it) } }; isDiscovering = false }
        runCatching { if (multicastLock?.isHeld == true) multicastLock?.release() }
    }

    fun stop() {
        connectedFlag = false; cleanupDiscoveryOnly(); readJob?.cancel()
        runCatching { writer?.close() }; runCatching { activeSocket?.close() }
        writer = null; activeSocket = null; _status.value = P2pStatus.Idle
    }

    companion object {
        private const val SERVICE_TYPE = "_botmat._tcp."
        private const val DEFAULT_UDP_PORT = 45454
    }
}
