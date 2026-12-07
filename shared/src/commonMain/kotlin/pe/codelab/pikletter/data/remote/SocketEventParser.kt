package pe.codelab.pikletter.data.remote

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import pe.codelab.pikletter.domain.model.Challenge
import pe.codelab.pikletter.domain.model.PlayerScore
import pe.codelab.pikletter.domain.model.ServerEvent

/** Converts Socket.IO event packets into typed domain events. */
internal object SocketEventParser {
    fun parse(packet: String): ServerEvent? = runCatching {
        val values = Json.parseToJsonElement(packet.removePrefix("42")).jsonArray
        val eventName = values.getOrNull(0)?.jsonPrimitive?.contentOrNull ?: return null
        val payload = values.getOrNull(1) as? JsonObject
        when (eventName) {
            "GAME_CONNECTED" -> ServerEvent.Connected
            "QUEUE_JOINED" -> ServerEvent.QueueJoined
            "QUEUE_STATUS" -> ServerEvent.QueueStatus(payload.int("playersInQueue"))
            "QUEUE_LEFT" -> ServerEvent.QueueLeft
            "MATCH_FOUND" -> ServerEvent.MatchFound
            "ROUND_STARTED" -> ServerEvent.RoundStarted(
                round = payload.int("round"),
                totalRounds = payload.int("totalRounds", 5),
                challenge = Challenge(
                    image = payload.string("image", "⚡"),
                    hint = payload.string("hint"),
                    letters = payload?.get("letters")?.jsonArray?.mapNotNull {
                        it.jsonPrimitive.contentOrNull
                    }.orEmpty(),
                    durationMs = payload.int("durationMs", 15_000)
                )
            )
            "ANSWER_RESULT" -> ServerEvent.AnswerResult(
                correct = payload.boolean("correct"),
                points = payload.int("points"),
                message = payload.string("message", "Not quite. Try again!")
            )
            "PLAYER_PROGRESS" -> ServerEvent.PlayerProgress(payload.players("scoreboard"))
            "ROUND_FINISHED" -> ServerEvent.RoundFinished(
                standings = payload.players("scoreboard"),
                correctAnswer = payload.string("correctAnswer")
            )
            "MATCH_FINISHED" -> ServerEvent.MatchFinished(
                standings = payload.players("scoreboard"),
                leaderboard = payload.players("leaderboard")
            )
            "LEADERBOARD_UPDATED" -> ServerEvent.LeaderboardUpdated(payload.players("entries"))
            "GAME_ERROR" -> ServerEvent.Error(payload.string("message", "A server error occurred"))
            else -> null
        }
    }.getOrNull()

    private fun JsonObject?.int(key: String, default: Int = 0): Int =
        this?.get(key)?.jsonPrimitive?.intOrNull ?: default

    private fun JsonObject?.string(key: String, default: String = ""): String =
        this?.get(key)?.jsonPrimitive?.contentOrNull ?: default

    private fun JsonObject?.boolean(key: String): Boolean =
        this?.get(key)?.jsonPrimitive?.contentOrNull == "true"

    private fun JsonObject?.players(key: String): List<PlayerScore> =
        this?.get(key)?.jsonArray?.mapIndexedNotNull { index, element ->
            val player = element as? JsonObject ?: return@mapIndexedNotNull null
            PlayerScore(
                position = player.int("position", index + 1),
                nickname = player.string("nickname", "Player"),
                score = player.int("points", player.int("score")),
                connected = player.string("connected", "true") != "false"
            )
        }.orEmpty()
}
