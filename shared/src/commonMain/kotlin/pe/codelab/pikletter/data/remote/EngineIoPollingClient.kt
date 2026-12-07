package pe.codelab.pikletter.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.withCharset
import io.ktor.utils.io.charsets.Charsets
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import pe.codelab.pikletter.core.AppConfig

/** Engine.IO v4 long-polling transport. WebSocket is intentionally not used. */
internal class EngineIoPollingClient(
    private val onSocketEvent: (String) -> Unit,
    private val onConnectionChanged: (Boolean, String) -> Unit
) {
    private val httpClient = HttpClient {
        install(HttpTimeout) {
            connectTimeoutMillis = AppConfig.CONNECT_TIMEOUT_MS
            socketTimeoutMillis = AppConfig.SOCKET_TIMEOUT_MS
            requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS
        }
    }
    private val postMutex = Mutex()
    private var sessionId: String? = null

    suspend fun runConnectionLoop() {
        while (currentCoroutineContext().isActive) {
            try {
                onConnectionChanged(false, "Connecting to server...")
                val handshakeResponse = httpClient.get(AppConfig.SOCKET_URL + AppConfig.ENGINE_QUERY)
                check(handshakeResponse.status.value in 200..299) {
                    "Handshake HTTP ${handshakeResponse.status.value}"
                }
                val handshake = handshakeResponse.bodyAsText()
                check(handshake.startsWith("0")) { "Invalid Engine.IO handshake" }
                val sid = Json.parseToJsonElement(handshake.drop(1)).jsonObject["sid"]
                    ?.jsonPrimitive?.contentOrNull ?: error("Missing Engine.IO SID")
                sessionId = sid
                postPacket("40")

                while (currentCoroutineContext().isActive) {
                    val response = httpClient.get("${AppConfig.SOCKET_URL}${AppConfig.ENGINE_QUERY}&sid=$sid")
                    check(response.status.value in 200..299) { "Polling HTTP ${response.status.value}" }
                    val body = response.bodyAsText()
                    if (body.isBlank()) continue
                    for (packet in body.split('\u001e')) {
                        if (packet.isBlank()) continue
                        when {
                            packet.startsWith("40") -> onConnectionChanged(true, "Connected to PIK LETTER")
                            packet.startsWith("42") -> onSocketEvent(packet)
                            packet == "2" -> postPacket("3")
                            packet == "3" || packet == "6" -> Unit
                            packet == "1" -> error("Server closed the Engine.IO session")
                            packet.startsWith("44") -> error("Socket.IO connection error")
                            packet.startsWith("41") -> error("Socket.IO namespace disconnected")
                            packet.startsWith("4") -> error("Engine.IO error: $packet")
                        }
                    }
                }
            } catch (cause: Exception) {
                if (cause !is kotlinx.coroutines.CancellationException) {
                    onConnectionChanged(false, "Disconnected. Reconnecting...")
                    println("PIXEL RUSH POLLING ERROR: ${cause.message}")
                    delay(AppConfig.RECONNECT_DELAY_MS)
                } else {
                    throw cause
                }
            } finally {
                sessionId = null
                onConnectionChanged(false, "Disconnected. Reconnecting...")
            }
        }
    }

    suspend fun sendEvent(name: String, payload: JsonObject? = null) {
        val values = if (payload == null) {
            JsonArray(listOf(JsonPrimitive(name)))
        } else {
            JsonArray(listOf(JsonPrimitive(name), payload))
        }
        postPacket("42$values")
    }

    private suspend fun postPacket(packet: String) {
        val sid = sessionId
        check(sid != null) { "No active Engine.IO session" }
        postMutex.withLock {
            val response = httpClient.post("${AppConfig.SOCKET_URL}${AppConfig.ENGINE_QUERY}&sid=$sid") {
                contentType(ContentType.Text.Plain.withCharset(Charsets.UTF_8))
                setBody(packet)
            }
            check(response.status.value in 200..299) { "Engine.IO POST HTTP ${response.status.value}" }
        }
    }

    fun close() {
        sessionId = null
        httpClient.close()
    }
}
