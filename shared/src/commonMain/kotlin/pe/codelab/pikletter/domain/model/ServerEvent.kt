package pe.codelab.pikletter.domain.model

sealed interface ServerEvent {
    data object Connected : ServerEvent
    data object QueueJoined : ServerEvent
    data class QueueStatus(val playersInQueue: Int) : ServerEvent
    data object QueueLeft : ServerEvent
    data object MatchFound : ServerEvent
    data class RoundStarted(
        val round: Int,
        val totalRounds: Int,
        val challenge: Challenge
    ) : ServerEvent
    data class AnswerResult(val correct: Boolean, val points: Int, val message: String) : ServerEvent
    data class PlayerProgress(val standings: List<PlayerScore>) : ServerEvent
    data class RoundFinished(val standings: List<PlayerScore>, val correctAnswer: String) : ServerEvent
    data class MatchFinished(val standings: List<PlayerScore>, val leaderboard: List<PlayerScore>) : ServerEvent
    data class LeaderboardUpdated(val entries: List<PlayerScore>) : ServerEvent
    data class Error(val message: String) : ServerEvent
}
