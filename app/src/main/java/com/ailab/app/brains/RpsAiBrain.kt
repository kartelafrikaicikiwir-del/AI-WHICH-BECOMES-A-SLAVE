package com.ailab.app.brains

import com.ailab.app.data.AiMemoryStore
import org.json.JSONObject
import kotlin.random.Random

enum class RpsMove(val label: String, val emoji: String) {
    ROCK("Batu", "✊"),
    PAPER("Kertas", "✋"),
    SCISSORS("Gunting", "✌️")
}

data class RpsRoundResult(
    val userMove: RpsMove,
    val aiMove: RpsMove,
    val outcome: String, // "WIN" (AI menang), "LOSE" (User menang), "DRAW"
    val aiConfidence: Float,
    val rewardEarned: Int
)

class RpsAiBrain(private val store: AiMemoryStore) {
    private val markovKey = "rps_markov"
    private val markov: JSONObject = store.getJsonObject(markovKey)
    private var lastState: String = "START"

    var aiWins: Int = store.getInt("rps_ai_wins", 0)
        private set
    var userWins: Int = store.getInt("rps_user_wins", 0)
        private set
    var draws: Int = store.getInt("rps_draws", 0)
        private set

    private fun counterOf(move: RpsMove): RpsMove = when (move) {
        RpsMove.ROCK -> RpsMove.PAPER
        RpsMove.PAPER -> RpsMove.SCISSORS
        RpsMove.SCISSORS -> RpsMove.ROCK
    }

    fun play(userMove: RpsMove): RpsRoundResult {
        val stateCounts = markov.optJSONObject(lastState)
        var predictedUserMove = RpsMove.entries.random()
        var confidence = 0.33f

        if (stateCounts != null && stateCounts.length() > 0) {
            var total = 0
            var bestMove = RpsMove.ROCK
            var bestCount = -1
            for (m in RpsMove.entries) {
                val c = stateCounts.optInt(m.name, 0)
                total += c
                if (c > bestCount) {
                    bestCount = c
                    bestMove = m
                }
            }
            if (total > 0) {
                predictedUserMove = bestMove
                confidence = (bestCount.toFloat() / total.toFloat()).coerceIn(0.33f, 0.99f)
            }
        }

        val aiMove = if (Random.nextFloat() < 0.85f) counterOf(predictedUserMove) else RpsMove.entries.random()

        val outcome = when {
            aiMove == userMove -> "DRAW"
            aiMove == counterOf(userMove) -> "WIN"
            else -> "LOSE"
        }

        val reward = when (outcome) {
            "WIN" -> { aiWins++; 12 }
            "DRAW" -> { draws++; 4 }
            else -> { userWins++; 0 }
        }

        // Update Markov Chain
        val updateObj = markov.optJSONObject(lastState) ?: JSONObject()
        updateObj.put(userMove.name, updateObj.optInt(userMove.name, 0) + 1)
        markov.put(lastState, updateObj)
        lastState = "${userMove.name}_$outcome"

        store.addPoints(reward)
        store.saveJsonObject(markovKey, markov)
        store.saveInt("rps_ai_wins", aiWins)
        store.saveInt("rps_user_wins", userWins)
        store.saveInt("rps_draws", draws)

        return RpsRoundResult(userMove, aiMove, outcome, confidence, reward)
    }
}
