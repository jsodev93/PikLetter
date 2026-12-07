package pe.codelab.pikletter.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import pe.codelab.pikletter.data.remote.EngineIoPollingClient
import pe.codelab.pikletter.data.remote.SocketEventParser
import pe.codelab.pikletter.domain.model.ConnectionState
import pe.codelab.pikletter.domain.model.ServerEvent
import pe.codelab.pikletter.domain.repository.GameRepository

internal class GameRepositoryImpl(
    private val scope: CoroutineScope
) : GameRepository {
    private val _connectionState = MutableStateFlow(ConnectionState())
    override val connectionState = _connectionState.asStateFlow()

    private val _events = MutableSharedFlow<ServerEvent>(extraBufferCapacity = 64)
    override val events = _events.asSharedFlow()

    private var connectionJob: Job? = null
    private val transport = EngineIoPollingClient(
        onSocketEvent = { packet ->
            SocketEventParser.parse(packet)?.let { event ->
                _events.tryEmit(event)
            }
        },
        onConnectionChanged = { connected, message ->
            _connectionState.value = ConnectionState(connected, message)
        }
    )

    override fun connect() {
        if (connectionJob?.isActive == true) return
        connectionJob = scope.launch { transport.runConnectionLoop() }
    }

    override suspend fun joinQueue(nickname: String) {
        transport.sendEvent("JOIN_QUEUE", JsonObject(mapOf("nickname" to JsonPrimitive(nickname))))
    }

    override suspend fun leaveQueue() = transport.sendEvent("LEAVE_QUEUE")

    override suspend fun submitAnswer(answer: String) {
        transport.sendEvent("SUBMIT_ANSWER", JsonObject(mapOf("answer" to JsonPrimitive(answer))))
    }

    override suspend fun requestLeaderboard() = transport.sendEvent("GET_LEADERBOARD")

    override fun close() {
        connectionJob?.cancel()
        connectionJob = null
        transport.close()
        _connectionState.value = ConnectionState(false, "Disconnected")
    }
}
