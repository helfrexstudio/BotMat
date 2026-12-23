package com.example.net

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import okio.ByteString.Companion.toByteString
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Lightweight, zero-dependency MQTT 3.1.1 over TLS WebSocket (WSS) client.
 * Allows BotMat devices anywhere in the world (Wi-Fi, 4G, 5G, across NATs and countries)
 * to broadcast live matchmaking signals and exchange chess moves directly through public
 * MQTT relays without requiring any custom developer-hosted game server.
 */
class GlobalMqttRelayClient(
    private val relays: List<String> = DEFAULT_RELAYS
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    private val packetIdCounter = AtomicInteger(1)
    private val closed = AtomicBoolean(true)
    private val connected = AtomicBoolean(false)
    private var relayIndex = 0
    private var webSocket: WebSocket? = null
    private var keepAliveJob: Job? = null
    private var reconnectJob: Job? = null
    private var connackTimeoutJob: Job? = null
    private val rxBuffer = ByteArrayOutputStream()
    private val subscriptions = linkedSetOf<String>()

    var onConnected: (() -> Unit)? = null
    var onConnectionStateChanged: ((Boolean) -> Unit)? = null
    var onMessage: ((topic: String, payload: String) -> Unit)? = null

    fun isConnected(): Boolean = connected.get()

    fun start() {
        closed.set(false)
        relayIndex = 0
        connectToCurrentRelay()
    }

    fun stop() {
        closed.set(true)
        connected.set(false)
        keepAliveJob?.cancel()
        reconnectJob?.cancel()
        connackTimeoutJob?.cancel()
        keepAliveJob = null
        reconnectJob = null
        connackTimeoutJob = null
        synchronized(rxBuffer) { rxBuffer.reset() }
        val ws = webSocket
        webSocket = null
        if (ws != null) {
            runCatching { ws.send(byteArrayOf(0xE0.toByte(), 0x00).toByteString()) } // DISCONNECT
            runCatching { ws.close(1000, "closed") }
        }
        synchronized(subscriptions) { subscriptions.clear() }
        onConnectionStateChanged?.invoke(false)
    }

    fun subscribe(topic: String) {
        val shouldSend = synchronized(subscriptions) {
            val added = subscriptions.add(topic)
            added && connected.get()
        }
        if (shouldSend) sendSubscribe(topic)
    }

    fun unsubscribe(topic: String) {
        val wasPresent = synchronized(subscriptions) { subscriptions.remove(topic) }
        if (wasPresent && connected.get()) sendUnsubscribe(topic)
    }

    fun publish(topic: String, payload: String): Boolean {
        if (!connected.get()) return false
        val ws = webSocket ?: return false
        return runCatching {
            ws.send(buildPublishPacket(topic, payload).toByteString())
        }.getOrDefault(false)
    }

    private fun connectToCurrentRelay() {
        if (closed.get()) return
        val url = relays[relayIndex % relays.size]
        connected.set(false)
        onConnectionStateChanged?.invoke(false)
        synchronized(rxBuffer) { rxBuffer.reset() }

        val request = Request.Builder()
            .url(url)
            .header("Sec-WebSocket-Protocol", "mqtt")
            .build()

        connackTimeoutJob?.cancel()
        val ws = okHttp.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (closed.get() || webSocket !== this@GlobalMqttRelayClient.webSocket) return
                val clientId = "bm_${UUID.randomUUID().toString().replace("-", "").take(14)}"
                webSocket.send(buildConnectPacket(clientId).toByteString())
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                if (closed.get() || webSocket !== this@GlobalMqttRelayClient.webSocket) return
                handleIncomingBytes(bytes.toByteArray())
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (webSocket !== this@GlobalMqttRelayClient.webSocket) return
                handleDisconnectAndRotate()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (webSocket !== this@GlobalMqttRelayClient.webSocket) return
                handleDisconnectAndRotate()
            }
        })
        webSocket = ws

        connackTimeoutJob = scope.launch {
            delay(8_000)
            if (!closed.get() && !connected.get() && webSocket === ws) {
                runCatching { ws.cancel() }
                handleDisconnectAndRotate()
            }
        }
    }

    private fun handleDisconnectAndRotate() {
        if (closed.get()) return
        connected.set(false)
        keepAliveJob?.cancel()
        connackTimeoutJob?.cancel()
        onConnectionStateChanged?.invoke(false)
        webSocket = null
        relayIndex = (relayIndex + 1) % relays.size
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(1_800)
            if (!closed.get()) connectToCurrentRelay()
        }
    }

    private fun handleIncomingBytes(chunk: ByteArray) {
        synchronized(rxBuffer) {
            rxBuffer.write(chunk)
            var data = rxBuffer.toByteArray()
            var offset = 0
            while (offset < data.size) {
                val header = data[offset].toInt() and 0xFF
                val remResult = decodeRemainingLength(data, offset + 1) ?: break
                val (remainingLength, lengthBytes) = remResult
                val totalSize = 1 + lengthBytes + remainingLength
                if (offset + totalSize > data.size) break
                val bodyStart = offset + 1 + lengthBytes
                val bodyEnd = bodyStart + remainingLength
                handlePacket(header, data, bodyStart, bodyEnd)
                offset += totalSize
            }
            rxBuffer.reset()
            if (offset < data.size) {
                rxBuffer.write(data, offset, data.size - offset)
            }
        }
    }

    private fun handlePacket(header: Int, data: ByteArray, bodyStart: Int, bodyEnd: Int) {
        when (header ushr 4) {
            2 -> { // CONNACK
                if (bodyEnd - bodyStart >= 2 && (data[bodyStart + 1].toInt() and 0xFF) == 0) {
                    connackTimeoutJob?.cancel()
                    connected.set(true)
                    onConnectionStateChanged?.invoke(true)
                    val topics = synchronized(subscriptions) { subscriptions.toList() }
                    topics.forEach { sendSubscribe(it) }
                    startKeepAlive()
                    onConnected?.invoke()
                } else {
                    handleDisconnectAndRotate()
                }
            }
            3 -> { // PUBLISH
                val qos = (header ushr 1) and 0x03
                var pos = bodyStart
                if (pos + 2 > bodyEnd) return
                val topicLen = ((data[pos].toInt() and 0xFF) shl 8) or (data[pos + 1].toInt() and 0xFF)
                pos += 2
                if (pos + topicLen > bodyEnd) return
                val topic = String(data, pos, topicLen, Charsets.UTF_8)
                pos += topicLen
                if (qos > 0) {
                    if (pos + 2 > bodyEnd) return
                    val pktIdHi = data[pos]
                    val pktIdLo = data[pos + 1]
                    pos += 2
                    if (qos == 1) {
                        // Send PUBACK for QoS 1
                        webSocket?.send(byteArrayOf(0x40, 0x02, pktIdHi, pktIdLo).toByteString())
                    }
                }
                val payload = String(data, pos, bodyEnd - pos, Charsets.UTF_8)
                onMessage?.invoke(topic, payload)
            }
            // SUBACK (9), UNSUBACK (11), PINGRESP (13) require no action
        }
    }

    private fun startKeepAlive() {
        keepAliveJob?.cancel()
        keepAliveJob = scope.launch {
            while (!closed.get() && connected.get()) {
                delay(15_000)
                if (!closed.get() && connected.get()) {
                    runCatching { webSocket?.send(byteArrayOf(0xC0.toByte(), 0x00).toByteString()) } // PINGREQ
                }
            }
        }
    }

    private fun sendSubscribe(topic: String) {
        val ws = webSocket ?: return
        runCatching { ws.send(buildSubscribePacket(topic).toByteString()) }
    }

    private fun sendUnsubscribe(topic: String) {
        val ws = webSocket ?: return
        runCatching { ws.send(buildUnsubscribePacket(topic).toByteString()) }
    }

    private fun buildConnectPacket(clientId: String): ByteArray {
        val body = ByteArrayOutputStream()
        writeMqttString(body, "MQTT")
        body.write(4) // Protocol Level 4 (MQTT 3.1.1)
        body.write(0x02) // Clean Session
        body.write(0)
        body.write(30) // Keep Alive = 30s
        writeMqttString(body, clientId)
        return framePacket(0x10, body.toByteArray())
    }

    private fun buildSubscribePacket(topic: String): ByteArray {
        val body = ByteArrayOutputStream()
        val pid = nextPacketId()
        body.write((pid ushr 8) and 0xFF)
        body.write(pid and 0xFF)
        writeMqttString(body, topic)
        body.write(0) // QoS 0
        return framePacket(0x82, body.toByteArray())
    }

    private fun buildUnsubscribePacket(topic: String): ByteArray {
        val body = ByteArrayOutputStream()
        val pid = nextPacketId()
        body.write((pid ushr 8) and 0xFF)
        body.write(pid and 0xFF)
        writeMqttString(body, topic)
        return framePacket(0xA2, body.toByteArray())
    }

    private fun buildPublishPacket(topic: String, payload: String): ByteArray {
        val body = ByteArrayOutputStream()
        writeMqttString(body, topic)
        body.write(payload.toByteArray(Charsets.UTF_8))
        return framePacket(0x30, body.toByteArray())
    }

    private fun nextPacketId(): Int = ((packetIdCounter.getAndIncrement() and 0x7FFF).coerceAtLeast(1))

    private fun framePacket(header: Int, body: ByteArray): ByteArray {
        val out = ByteArrayOutputStream(body.size + 5)
        out.write(header)
        var x = body.size
        do {
            var digit = x % 128
            x /= 128
            if (x > 0) digit = digit or 0x80
            out.write(digit)
        } while (x > 0)
        out.write(body)
        return out.toByteArray()
    }

    private fun writeMqttString(out: ByteArrayOutputStream, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        out.write((bytes.size ushr 8) and 0xFF)
        out.write(bytes.size and 0xFF)
        out.write(bytes)
    }

    private fun decodeRemainingLength(data: ByteArray, start: Int): Pair<Int, Int>? {
        var multiplier = 1
        var value = 0
        var count = 0
        while (true) {
            if (start + count >= data.size) return null
            val encoded = data[start + count].toInt() and 0xFF
            count++
            value += (encoded and 0x7F) * multiplier
            if ((encoded and 0x80) == 0) return value to count
            multiplier *= 128
            if (count >= 4) return null
        }
    }

    companion object {
        val DEFAULT_RELAYS = listOf(
            "wss://broker.emqx.io:8084/mqtt",
            "wss://broker.hivemq.com:8884/mqtt",
            "wss://test.mosquitto.org:8081/mqtt"
        )
    }
}
