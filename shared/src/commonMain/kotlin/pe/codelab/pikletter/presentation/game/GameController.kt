package pe.codelab.pikletter.presentation.game

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.codelab.pikletter.core.AppConfig
import pe.codelab.pikletter.data.repository.GameRepositoryImpl
import pe.codelab.pikletter.domain.model.GamePage
import pe.codelab.pikletter.domain.model.GameUiState
import pe.codelab.pikletter.domain.model.ServerEvent
import pe.codelab.pikletter.domain.repository.GameRepository

/** Presentation state holder. Compose observes StateFlow; networking stays outside the UI. */
class GameController internal constructor(
    private val scope: CoroutineScope,
    private val repository: GameRepository
) {
    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private var eventJob: Job? = null
    private var queueTimerJob: Job? = null
    private var queueCountdownStarted = false
    private var roundTimerJob: Job? = null

    fun start() {
        if (eventJob?.isActive == true) return
        eventJob = scope.launch {
            launch {
                repository.connectionState.collect { connection ->
                    _state.value = _state.value.copy(connection = connection)
                }
            }
            launch {
                repository.events.collect(::handleEvent)
            }
        }
        repository.connect()
    }

    fun setNickname(value: String) {
        if (!_state.value.isSearching && value.length <= 16) {
            _state.value = _state.value.copy(nickname = value)
        }
    }

    fun toggleTheme() {
        _state.value = _state.value.copy(isDarkTheme = !_state.value.isDarkTheme)
    }

    fun toggleSound() {
        _state.value = _state.value.copy(isSoundEnabled = !_state.value.isSoundEnabled)
    }

    fun toggleMusic() {
        _state.value = _state.value.copy(isMusicEnabled = !_state.value.isMusicEnabled)
    }

    fun openLeaderboard() {
        _state.value = _state.value.copy(page = GamePage.LEADERBOARD, isLeaderboardLoading = true)
        launchSafely(
            errorMessage = "Could not load the leaderboard",
            onFailure = { _state.value = _state.value.copy(isLeaderboardLoading = false, feedback = "Could not load the leaderboard") }
        ) {
            repository.requestLeaderboard()
        }
    }

    fun closeLeaderboard() {
        _state.value = _state.value.copy(page = GamePage.HOME)
    }

    fun refreshLeaderboard() {
        _state.value = _state.value.copy(isLeaderboardLoading = true)
        launchSafely(
            errorMessage = "Could not refresh the leaderboard",
            onFailure = { _state.value = _state.value.copy(isLeaderboardLoading = false) }
        ) {
            repository.requestLeaderboard()
        }
    }

    fun joinQueue() {
        val nickname = _state.value.nickname.trim()
        if (nickname.length < 2 || !_state.value.connection.isConnected || _state.value.isSearching) return
        launchSafely("Could not join matchmaking") {
            repository.joinQueue(nickname)
        }
    }

    fun leaveQueue() {
        launchSafely("Could not cancel matchmaking") {
            repository.leaveQueue()
        }
    }

    fun selectLetter(index: Int) {
        val current = _state.value
        if (index !in current.challenge.letters.indices || index in current.selectedLetterIndexes) return
        _state.value = current.copy(selectedLetterIndexes = current.selectedLetterIndexes + index)
    }

    fun removeSelectedLetter(position: Int) {
        val current = _state.value
        if (position !in current.selectedLetterIndexes.indices) return
        _state.value = current.copy(
            selectedLetterIndexes = current.selectedLetterIndexes.toMutableList().also { it.removeAt(position) }
        )
    }

    fun clearSelection() {
        val current = _state.value
        if (current.selectedLetterIndexes.isNotEmpty()) {
            _state.value = current.copy(selectedLetterIndexes = emptyList())
            }
    }

    fun submitAnswer() {
        val current = _state.value
        if (!current.connection.isConnected || current.selectedLetterIndexes.size != current.challenge.letters.size) return
        val answer = current.selectedWord
        if (answer.isBlank()) return
        launchSafely("Could not submit your answer") {
            repository.submitAnswer(answer)
        }
    }

    fun backToHomeAfterMatch() {
        _state.value = _state.value.copy(isMatchFinished = false, feedback = "", page = GamePage.HOME)
    }

    fun close() {
        queueTimerJob?.cancel()
        roundTimerJob?.cancel()
        eventJob?.cancel()
        repository.close()
    }

    private fun handleEvent(event: ServerEvent) {
        when (event) {
            ServerEvent.Connected -> showFeedback("Connected to PIK LETTER")
            ServerEvent.QueueJoined -> {
                _state.value = _state.value.copy(isSearching = true, feedback = "Finding players...")
                restartQueueTimerIfReady()
            }
            is ServerEvent.QueueStatus -> {
                _state.value = _state.value.copy(playersInQueue = event.playersInQueue)
                restartQueueTimerIfReady()
            }
            ServerEvent.QueueLeft -> {
                queueTimerJob?.cancel()
                queueTimerJob = null
                queueCountdownStarted = false
                _state.value = _state.value.copy(
                    isSearching = false,
                    playersInQueue = 0,
                    queueSecondsLeft = 0,
                    feedback = "Matchmaking cancelled"
                )
            }
            ServerEvent.MatchFound -> {
                queueTimerJob?.cancel()
                queueTimerJob = null
                queueCountdownStarted = false
                roundTimerJob?.cancel()
                _state.value = _state.value.copy(
                    isSearching = false,
                    isMatchActive = true,
                    isMatchFinished = false,
                    round = 0,
                    queueSecondsLeft = 0,
                    roundSecondsLeft = 0,
                    score = 0,
                    standings = emptyList(),
                    selectedLetterIndexes = emptyList(),
                    feedback = "MATCH FOUND!"
                )
            }
            is ServerEvent.RoundStarted -> {
                val challenge = event.challenge
                _state.value = _state.value.copy(
                    round = event.round,
                    totalRounds = event.totalRounds,
                    challenge = challenge,
                    roundSecondsLeft = (challenge.durationMs / 1000).coerceAtLeast(1),
                    selectedLetterIndexes = emptyList(),
                    feedback = "ROUND ${event.round}"
                )
                startRoundTimer(challenge.durationMs)
            }
            is ServerEvent.AnswerResult -> {
                val current = _state.value

                _state.value = current.copy(
                    feedback = if (event.correct) {
                        "Correct! +${event.points} points"
                    } else {
                        event.message
                    },
                    selectedLetterIndexes = current.selectedLetterIndexes,
                    answerCelebrationId = if (event.correct) {
                        current.answerCelebrationId + 1
                    } else {
                        current.answerCelebrationId
                    }
                )
            }
            is ServerEvent.PlayerProgress -> updateStandings(event.standings)
            is ServerEvent.RoundFinished -> {
                roundTimerJob?.cancel()
                updateStandings(event.standings)

                _state.value = _state.value.copy(
                    roundSecondsLeft = 0,
                    feedback = "Correct answer: ${event.correctAnswer}"

                    // Do not clear selectedLetterIndexes here.
                    // RoundStarted will clear them for the next challenge.
                )
            }
            is ServerEvent.MatchFinished -> {
                roundTimerJob?.cancel()
                val finalScore = event.standings.firstOrNull {
                    it.nickname.equals(_state.value.nickname.trim(), ignoreCase = true)
                }?.score ?: _state.value.score
                _state.value = _state.value.copy(
                    standings = event.standings,
                    leaderboard = event.leaderboard,
                    score = finalScore,
                    isMatchActive = false,
                    isMatchFinished = true,
                    isLeaderboardLoading = false,
                    feedback = "MATCH COMPLETED!"
                )
            }
            is ServerEvent.LeaderboardUpdated -> {
                _state.value = _state.value.copy(leaderboard = event.entries, isLeaderboardLoading = false)
            }
            is ServerEvent.Error -> {
                _state.value = _state.value.copy(feedback = event.message, isLeaderboardLoading = false)
            }
        }
    }

    private fun updateStandings(standings: List<pe.codelab.pikletter.domain.model.PlayerScore>) {
        val current = _state.value
        val ownScore = standings.firstOrNull { it.nickname.equals(current.nickname.trim(), ignoreCase = true) }?.score
        _state.value = current.copy(standings = standings, score = ownScore ?: current.score)
    }

    private fun restartQueueTimerIfReady() {
        val current = _state.value
        if (!current.isSearching || current.playersInQueue < 2) {
            queueTimerJob?.cancel()
            queueTimerJob = null
            queueCountdownStarted = false
            _state.value = _state.value.copy(queueSecondsLeft = 0)
            return
        }
        if (queueCountdownStarted) return
        queueCountdownStarted = true
        queueTimerJob = scope.launch {
            for (seconds in AppConfig.QUEUE_WAIT_SECONDS downTo 1) {
                _state.value = _state.value.copy(queueSecondsLeft = seconds)
                delay(1_000)
                val latest = _state.value
                if (!latest.isSearching || latest.playersInQueue < 2) break
            }
            _state.value = _state.value.copy(queueSecondsLeft = 0)
            queueTimerJob = null
        }
    }

    private fun startRoundTimer(durationMs: Int) {
        roundTimerJob?.cancel()
        roundTimerJob = scope.launch {
            val totalSeconds = (durationMs / 1000).coerceAtLeast(1)
            for (seconds in totalSeconds downTo 1) {
                _state.value = _state.value.copy(roundSecondsLeft = seconds)
                delay(1_000)
                if (!_state.value.isMatchActive) break
            }
            _state.value = _state.value.copy(roundSecondsLeft = 0)
        }
    }

    private fun launchSafely(
        errorMessage: String,
        onFailure: () -> Unit = { showFeedback(errorMessage) },
        action: suspend () -> Unit
    ) {
        scope.launch {
            try {
                action()
            } catch (cause: CancellationException) {
                throw cause
            } catch (_: Exception) {
                onFailure()
            }
        }
    }

    private fun showFeedback(message: String) {
        _state.value = _state.value.copy(feedback = message)
    }
}

/** Composition root kept small so replacing implementations later is straightforward. */
object GameControllerFactory {
    fun create(scope: CoroutineScope): GameController =
        GameController(scope, GameRepositoryImpl(scope))
}
