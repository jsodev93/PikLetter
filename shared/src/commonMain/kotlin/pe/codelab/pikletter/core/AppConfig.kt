package pe.codelab.pikletter.core

/** Network configuration shared by Android, Desktop, Web and iOS. */
object AppConfig {
    const val SOCKET_URL = "https://codelab.pe/realtime-counter/socket.io/"
    const val ENGINE_QUERY = "?EIO=4&transport=polling"
    const val MAX_PLAYERS = 8
    const val MIN_PLAYERS = 2
    const val QUEUE_WAIT_SECONDS = 8
    const val RECONNECT_DELAY_MS = 3_000L
    const val CONNECT_TIMEOUT_MS = 20_000L
    const val SOCKET_TIMEOUT_MS = 90_000L
}
