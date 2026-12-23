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
import java.util.concurrent.ConcurrentHashMap

data class PeerIdentity(
    val name: String,
    val countryCode: String
)

sealed class P2pStatus {
    data object Idle : P2pStatus()
    data class Searching(val elapsedSeconds: Int, val relayConnected: Boolean = false) : P2pStatus()
    data class Connected(val isHost: Boolean, val peerIdentity: PeerIdentity) : P2pStatus()
    data class Disconnected(val reason: String) : P2pStatus()
    data class Error(val message: String) : P2pStatus()
}

/**
 * Serverless global + local P2P matchmaking manager.
 *
 * When a player taps "Find Opponent", the device immediately begins broadcasting its own
 * live matchmaking signal over global encrypted WebSocket relays (so two phones in any
 * countries on Wi-Fi/4G/5G match directly with no developer-hosted game server) AND also
 * listens on the local network for instant LAN fallback if offline.
 */
class PeerMatchmakingManager(context: Context) {
    private val appContext = context.applicationContext
    private val nsdManager = appContext.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val nodeId = UUID.randomUUID().toString().replace("-", "").take(12)
    private var myIdentity = PeerIdentity(name = "Player", countryCode = "UN")

    // Global cross-country internet signaling transport
    private val relayClient = GlobalMqttRelayClient()
    @Volatile private var usingRelayTransport = false
    @Volatile private var relayReady = false
    @Volatile private var activeRoomTopic: String? = null
    @Volatile private var pendingInviteRoom: String? = null
    @Volatile private var pendingInvitePeer: String? = null
    @Volatile private var pendingInviteAtMs: Long = 0L
    @Volatile private var activePeerId: String? = null
    private val seenMessageIds = ConcurrentHashMap.newKeySet<String>()
    private var moveSeq = 0

    // Optional local-network direct socket fallback
    private var serverSocket: ServerSocket? = null
    private var activeSocket: Socket? = null
    private var writer: BufferedWriter? = null
    private var multicastLock: WifiManager.MulticastLock? = null

    private var timerJob: Job? = null
    private var lobbyBroadcastJob: Job? = null
    private var roomHeartbeatJob: Job? = null
    private var acceptJob: Job? = null
    private var udpListenJob: Job? = null
    private var udpBroadcastJob: Job? = null
    private var readJob: Job? = null

    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private var isRegistered = false
    private var isDiscovering = false
    @Volatile private var connectedFlag = false
    @Volatile private var isHostFlag = false

    private val _status = MutableStateFlow<P2pStatus>(P2pStatus.Idle)
    val status: StateFlow<P2pStatus> = _status.asStateFlow()

    var onMoveReceived: ((String) -> Unit)? = null
    var onResignReceived: (() -> Unit)? = null
    var onColorAssigned: ((Boolean, PeerIdentity) -> Unit)? = null
    var onPeerIdentityUpdated: ((PeerIdentity) -> Unit)? = null

    init {
        relayClient.onConnectionStateChanged = { isReady ->
            relayReady = isReady
            val current = _status.value
            if (current is P2pStatus.Searching && !connectedFlag) {
                _status.value = current.copy(relayConnected = isReady)
            }
        }
        relayClient.onConnected = {
            if (!connectedFlag) {
                relayClient.subscribe(LOBBY_TOPIC)
                relayClient.subscribe(peerTopic(nodeId))
                sendLobbyPresence()
            } else {
                activeRoomTopic?.let { relayClient.subscribe(it) }
            }
        }
        relayClient.onMessage = { topic, payload ->
            handleRelayMessage(topic, payload)
        }
    }

    fun startAutoMatch(playerName: String, countryCode: String) {
        stop()
        connectedFlag = false
        usingRelayTransport = false
        activeRoomTopic = null
        pendingInviteRoom = null
        pendingInvitePeer = null
        pendingInviteAtMs = 0L
        activePeerId = null
        seenMessageIds.clear()
        moveSeq = 0

        myIdentity = PeerIdentity(
            name = sanitizeName(playerName),
            countryCode = sanitizeCountry(countryCode)
        )
        _status.value = P2pStatus.Searching(elapsedSeconds = 0, relayConnected = false)

        timerJob = scope.launch {
            var secs = 0
            while (!connectedFlag) {
                delay(1000)
                secs++
                if (!connectedFlag && _status.value is P2pStatus.Searching) {
                    _status.value = P2pStatus.Searching(secs, relayReady)
                }
            }
        }

        // 1. Primary: Global Internet Serverless P2P Signaling (works across countries & mobile networks)
        startGlobalSignaling()

        // 2. Secondary: Local LAN discovery fallback (works offline on same Wi-Fi)
        startLanDiscovery()
    }

    private fun startGlobalSignaling() {
        relayClient.start()
        relayClient.subscribe(LOBBY_TOPIC)
        relayClient.subscribe(peerTopic(nodeId))
        lobbyBroadcastJob = scope.launch {
            while (!connectedFlag) {
                if (relayClient.isConnected()) {
                    sendLobbyPresence()
                }
                delay(2_200)
            }
        }
    }

    private fun sendLobbyPresence() {
        val msg = JSONObject()
            .put("t", "p")
            .put("id", nodeId)
            .put("n", myIdentity.name)
            .put("c", myIdentity.countryCode)
            .put("ts", System.currentTimeMillis())
        relayClient.publish(LOBBY_TOPIC, msg.toString())
    }

    private fun handleRelayMessage(topic: String, raw: String) {
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return
        val fromId = json.optString("id")
        if (fromId.isBlank() || fromId == nodeId) return

        when (json.optString("t")) {
            "p" -> {
                if (connectedFlag || topic != LOBBY_TOPIC) return
                // Clear stale invite if peer hasn't accepted within 4 seconds
                val now = System.currentTimeMillis()
                if (pendingInvitePeer != null && now - pendingInviteAtMs > 4_000) {
                    pendingInviteRoom?.let { relayClient.unsubscribe(it) }
                    pendingInviteRoom = null
                    pendingInvitePeer = null
                }
                // Deterministic tie-breaker: higher nodeId always initiates invite
                if (nodeId > fromId && pendingInvitePeer == null) {
                    val room = "${fromId}_${nodeId}_${UUID.randomUUID().toString().take(6)}"
                    val roomTopic = roomTopic(room)
                    pendingInviteRoom = roomTopic
                    pendingInvitePeer = fromId
                    pendingInviteAtMs = now
                    relayClient.subscribe(roomTopic)
                    val invite = JSONObject()
                        .put("t", "inv")
                        .put("id", nodeId)
                        .put("room", room)
                        .put("n", myIdentity.name)
                        .put("c", myIdentity.countryCode)
                    relayClient.publish(peerTopic(fromId), invite.toString())
                }
            }

            "inv" -> {
                if (connectedFlag || topic != peerTopic(nodeId)) return
                val room = json.optString("room")
                if (room.isBlank() || !SAFE_ROOM_REGEX.matches(room)) return
                val peer = PeerIdentity(
                    name = sanitizeName(json.optString("n")),
                    countryCode = sanitizeCountry(json.optString("c"))
                )
                val roomTopic = roomTopic(room)
                relayClient.subscribe(roomTopic)
                val accept = JSONObject()
                    .put("t", "acc")
                    .put("id", nodeId)
                    .put("room", room)
                    .put("n", myIdentity.name)
                    .put("c", myIdentity.countryCode)
                relayClient.publish(peerTopic(fromId), accept.toString())
                onRelayMatchEstablished(isHost = false, peerId = fromId, peer = peer, roomTopic = roomTopic)
            }

            "acc" -> {
                if (connectedFlag || topic != peerTopic(nodeId)) return
                val room = json.optString("room")
                if (room.isBlank() || !SAFE_ROOM_REGEX.matches(room)) return
                val expectedRoom = roomTopic(room)
                if (pendingInviteRoom != expectedRoom || pendingInvitePeer != fromId) return
                val peer = PeerIdentity(
                    name = sanitizeName(json.optString("n")),
                    countryCode = sanitizeCountry(json.optString("c"))
                )
                onRelayMatchEstablished(isHost = true, peerId = fromId, peer = peer, roomTopic = expectedRoom)
                // Send hello confirmation into room so guest knows host received accept
                val hello = JSONObject()
                    .put("t", "hello")
                    .put("id", nodeId)
                    .put("n", myIdentity.name)
                    .put("c", myIdentity.countryCode)
                relayClient.publish(expectedRoom, hello.toString())
            }

            "hello" -> {
                if (!connectedFlag || !usingRelayTransport || topic != activeRoomTopic) return
                if (activePeerId != null && fromId != activePeerId) return
                val peer = PeerIdentity(
                    name = sanitizeName(json.optString("n")),
                    countryCode = sanitizeCountry(json.optString("c"))
                )
                _status.value = P2pStatus.Connected(isHostFlag, peer)
                onPeerIdentityUpdated?.invoke(peer)
            }

            "move" -> {
                if (!connectedFlag || !usingRelayTransport || topic != activeRoomTopic) return
                if (activePeerId != null && fromId != activePeerId) return
                val mid = json.optString("mid")
                if (mid.isNotBlank() && !seenMessageIds.add(mid)) return
                val uci = json.optString("uci").trim().lowercase()
                if (SAFE_UCI_REGEX.matches(uci)) {
                    onMoveReceived?.invoke(uci)
                }
            }

            "resign" -> {
                if (!connectedFlag || !usingRelayTransport || topic != activeRoomTopic) return
                if (activePeerId != null && fromId != activePeerId) return
                onResignReceived?.invoke()
            }

            "bye" -> {
                if (!connectedFlag || !usingRelayTransport || topic != activeRoomTopic) return
                if (activePeerId != null && fromId != activePeerId) return
                connectedFlag = false
                _status.value = P2pStatus.Disconnected("Opponent disconnected")
            }
        }
    }

    @Synchronized
    private fun onRelayMatchEstablished(
        isHost: Boolean,
        peerId: String,
        peer: PeerIdentity,
        roomTopic: String
    ) {
        if (connectedFlag) return
        connectedFlag = true
        usingRelayTransport = true
        isHostFlag = isHost
        activePeerId = peerId
        activeRoomTopic = roomTopic
        pendingInviteRoom = null
        pendingInvitePeer = null

        lobbyBroadcastJob?.cancel()
        relayClient.unsubscribe(LOBBY_TOPIC)
        cleanupLanOnly()

        _status.value = P2pStatus.Connected(isHost, peer)
        onColorAssigned?.invoke(isHost, peer)

        roomHeartbeatJob?.cancel()
        roomHeartbeatJob = scope.launch {
            while (connectedFlag && usingRelayTransport) {
                delay(10_000)
                if (connectedFlag && usingRelayTransport) {
                    val ping = JSONObject().put("t", "hb").put("id", nodeId)
                    relayClient.publish(roomTopic, ping.toString())
                }
            }
        }
    }

    private fun startLanDiscovery() {
        acquireMulticastLock()
        val ss = runCatching { ServerSocket(0).apply { reuseAddress = true } }.getOrNull() ?: return
        serverSocket = ss
        val localPort = ss.localPort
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
        usingRelayTransport = false
        isHostFlag = isHost
        activeSocket = socket
        writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))
        lobbyBroadcastJob?.cancel()
        relayClient.stop()
        cleanupLanOnly()

        val initialPeer = PeerIdentity(name = "Opponent", countryCode = "UN")
        _status.value = P2pStatus.Connected(isHost, initialPeer)
        sendTcpPacket(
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
                                name = sanitizeName(json.optString("name")),
                                countryCode = sanitizeCountry(json.optString("country"))
                            )
                            _status.value = P2pStatus.Connected(isHost, peer)
                            onPeerIdentityUpdated?.invoke(peer)
                        }
                        "move" -> {
                            val uci = json.optString("uci").trim().lowercase()
                            if (SAFE_UCI_REGEX.matches(uci)) onMoveReceived?.invoke(uci)
                        }
                        "resign" -> onResignReceived?.invoke()
                    }
                }
            } catch (_: Exception) {
            } finally {
                if (connectedFlag && !usingRelayTransport) {
                    connectedFlag = false
                    _status.value = P2pStatus.Disconnected("Opponent disconnected")
                }
            }
        }
    }

    fun sendMove(uci: String) {
        val cleanUci = uci.trim().lowercase()
        if (!SAFE_UCI_REGEX.matches(cleanUci)) return
        scope.launch {
            if (usingRelayTransport) {
                val topic = activeRoomTopic ?: return@launch
                val seq = ++moveSeq
                val msg = JSONObject()
                    .put("t", "move")
                    .put("id", nodeId)
                    .put("mid", "${nodeId}_$seq")
                    .put("uci", cleanUci)
                relayClient.publish(topic, msg.toString())
            } else {
                sendTcpPacket(JSONObject().put("type", "move").put("uci", cleanUci))
            }
        }
    }

    fun sendResign() {
        scope.launch {
            if (usingRelayTransport) {
                val topic = activeRoomTopic ?: return@launch
                val msg = JSONObject().put("t", "resign").put("id", nodeId)
                relayClient.publish(topic, msg.toString())
            } else {
                sendTcpPacket(JSONObject().put("type", "resign"))
            }
        }
    }

    private fun sendTcpPacket(json: JSONObject) {
        runCatching { writer?.apply { write(json.toString()); newLine(); flush() } }
    }

    private fun acquireMulticastLock() {
        runCatching {
            multicastLock = wifiManager?.createMulticastLock("botmat_p2p_lock")?.apply {
                setReferenceCounted(true)
                acquire()
            }
        }
    }

    private fun cleanupLanOnly() {
        timerJob?.cancel()
        acceptJob?.cancel()
        udpListenJob?.cancel()
        udpBroadcastJob?.cancel()
        runCatching { serverSocket?.close() }
        serverSocket = null
        val mgr = nsdManager ?: return
        if (isRegistered) {
            registrationListener?.let { runCatching { mgr.unregisterService(it) } }
            isRegistered = false
        }
        if (isDiscovering) {
            discoveryListener?.let { runCatching { mgr.stopServiceDiscovery(it) } }
            isDiscovering = false
        }
        runCatching { if (multicastLock?.isHeld == true) multicastLock?.release() }
    }

    fun stop() {
        if (usingRelayTransport && connectedFlag) {
            val topic = activeRoomTopic
            if (topic != null) {
                relayClient.publish(topic, JSONObject().put("t", "bye").put("id", nodeId).toString())
            }
        }
        connectedFlag = false
        usingRelayTransport = false
        activeRoomTopic = null
        pendingInviteRoom = null
        pendingInvitePeer = null
        activePeerId = null
        lobbyBroadcastJob?.cancel()
        roomHeartbeatJob?.cancel()
        relayClient.stop()
        cleanupLanOnly()
        readJob?.cancel()
        runCatching { writer?.close() }
        runCatching { activeSocket?.close() }
        writer = null
        activeSocket = null
        _status.value = P2pStatus.Idle
    }

    companion object {
        private const val SERVICE_TYPE = "_botmat._tcp."
        private const val DEFAULT_UDP_PORT = 45454
        private const val LOBBY_TOPIC = "helfrex/botmat/v1/lobby"
        private val SAFE_ROOM_REGEX = Regex("^[a-zA-Z0-9_]{6,48}$")
        private val SAFE_UCI_REGEX = Regex("^[a-h][1-8][a-h][1-8][qrbn]?$")

        private fun peerTopic(id: String) = "helfrex/botmat/v1/peer/$id"
        private fun roomTopic(room: String) = "helfrex/botmat/v1/room/$room"

        private fun sanitizeName(raw: String): String =
            raw.replace(Regex("[\\r\\n\\t~]"), " ").trim().take(20).ifBlank { "Player" }

        private fun sanitizeCountry(raw: String): String {
            val clean = raw.trim().uppercase()
            return if (clean.length == 2 && clean[0] in 'A'..'Z' && clean[1] in 'A'..'Z') clean else "UN"
        }
    }
}
