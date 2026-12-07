
package pe.codelab.pikletter.domain.model

data class PlayerScore(
    val position: Int,
    val nickname: String,
    val score: Int,
    val connected: Boolean = true
)

data class Challenge(
    val image: String = "⚡",
    val hint: String = "Get ready to play!",
    val letters: List<String> = emptyList(),
    val durationMs: Int = 15_000
)

enum class GamePage {
    HOME,
    LEADERBOARD
}

data class ConnectionState(
    val isConnected: Boolean = false,
    val message: String = "Connecting to server..."
)

data class GameUiState(
    val connection: ConnectionState = ConnectionState(),
    val nickname: String = "",
    val isSearching: Boolean = false,
    val playersInQueue: Int = 0,
    val queueSecondsLeft: Int = 0,
    val isMatchActive: Boolean = false,
    val round: Int = 0,
    val totalRounds: Int = 5,
    val challenge: Challenge = Challenge(),
    val roundSecondsLeft: Int = 0,
    val selectedLetterIndexes: List<Int> = emptyList(),
    val feedback: String = "",
    val score: Int = 0,
    val isMatchFinished: Boolean = false,
    val standings: List<PlayerScore> = emptyList(),
    val leaderboard: List<PlayerScore> = emptyList(),
    val isLeaderboardLoading: Boolean = false,
    val page: GamePage = GamePage.HOME,
    val isDarkTheme: Boolean = true,
    val isSoundEnabled: Boolean = true,
    val isMusicEnabled: Boolean = true,

    // Increments every time the server confirms a correct answer.
    val answerCelebrationId: Int = 0
) {
    val selectedWord: String
        get() = selectedLetterIndexes.joinToString("") { index ->
            challenge.letters.getOrElse(index) { "" }
        }
}
