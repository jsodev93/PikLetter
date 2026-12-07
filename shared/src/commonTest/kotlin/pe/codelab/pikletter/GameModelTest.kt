package pe.codelab.pikletter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import pe.codelab.pikletter.data.remote.SocketEventParser
import pe.codelab.pikletter.domain.model.GameUiState
import pe.codelab.pikletter.domain.model.ServerEvent

class GameModelTest {
    @Test
    fun selectedWordUsesSelectedLetterIndexesInOrder() {
        val state = GameUiState(
            challenge = pe.codelab.pikletter.domain.model.Challenge(letters = listOf("R", "A", "C", "E")),
            selectedLetterIndexes = listOf(2, 0, 3, 1)
        )
        assertEquals("CREA", state.selectedWord)
    }

    @Test
    fun soundEffectsAndBackgroundMusicAreEnabledByDefault() {
        val state = GameUiState()
        assertTrue(state.isSoundEnabled)
        assertTrue(state.isMusicEnabled)
    }

    @Test
    fun parserReadsRoundStartedPayload() {
        val event = SocketEventParser.parse(
            "42[\"ROUND_STARTED\",{\"round\":2,\"totalRounds\":5,\"image\":\"🚀\",\"hint\":\"A vehicle for space\",\"letters\":[\"T\",\"E\",\"R\",\"O\",\"K\"],\"durationMs\":12000}]"
        )
        val round = event as ServerEvent.RoundStarted
        assertEquals(2, round.round)
        assertEquals(5, round.totalRounds)
        assertEquals("🚀", round.challenge.image)
        assertEquals(listOf("T", "E", "R", "O", "K"), round.challenge.letters)
        assertEquals(12_000, round.challenge.durationMs)
    }

    @Test
    fun parserReadsLeaderboardScoreFromPointsOrScore() {
        val event = SocketEventParser.parse(
            "42[\"LEADERBOARD_UPDATED\",{\"entries\":[{\"position\":1,\"nickname\":\"PixelAce\",\"points\":250},{\"position\":2,\"nickname\":\"FastFox\",\"score\":180}]}]"
        ) as ServerEvent.LeaderboardUpdated
        assertEquals(listOf(250, 180), event.entries.map { it.score })
    }

    @Test
    fun parserIgnoresUnknownEvents() {
        assertNull(SocketEventParser.parse("42[\"UNKNOWN_EVENT\",{}]"))
    }
}
