package pe.codelab.pikletter.domain.repository

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import pe.codelab.pikletter.domain.model.ConnectionState
import pe.codelab.pikletter.domain.model.ServerEvent

interface GameRepository {
    val connectionState: StateFlow<ConnectionState>
    val events: SharedFlow<ServerEvent>
    fun connect()
    suspend fun joinQueue(nickname: String)
    suspend fun leaveQueue()
    suspend fun submitAnswer(answer: String)
    suspend fun requestLeaderboard()
    fun close()
}
