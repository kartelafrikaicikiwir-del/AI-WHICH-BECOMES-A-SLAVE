package com.ailab.app.brains

import com.ailab.app.data.AiMemoryStore
import org.json.JSONObject
import kotlin.random.Random

class TicTacToeAiBrain(private val store: AiMemoryStore) {
    private val qKey = "ttt_q_table"
    private val qTable: JSONObject = store.getJsonObject(qKey)
    private val alpha = 0.35
    private val gamma = 0.85
    private val history = mutableListOf<Pair<String, Int>>()

    var aiWins: Int = store.getInt("ttt_ai_wins", 0)
        private set
    var gamesPlayed: Int = store.getInt("ttt_games", 0)
        private set

    fun boardToState(board: List<String>): String = board.joinToString("") { if (it.isEmpty()) "-" else it }

    fun qTableSize(): Int = qTable.length()

    fun chooseMove(board: List<String>): Int {
        val available = board.indices.filter { board[it].isEmpty() }
        if (available.isEmpty()) return -1

        val state = boardToState(board)
        val epsilon = (0.45 - (gamesPlayed * 0.015)).coerceAtLeast(0.08)

        val chosen = if (Random.nextDouble() < epsilon) {
            available.random()
        } else {
            val stateObj = qTable.optJSONObject(state)
            var bestMove = available.random()
            var bestQ = Double.NEGATIVE_INFINITY
            for (move in available) {
                val q = stateObj?.optDouble(move.toString(), 0.0) ?: 0.0
                if (q > bestQ) {
                    bestQ = q
                    bestMove = move
                }
            }
            bestMove
        }
        history.add(state to chosen)
        return chosen
    }

    fun finishGame(result: String): Int { // "AI", "USER", "DRAW"
        gamesPlayed++
        val reward = when (result) {
            "AI" -> { aiWins++; 1.0 }
            "DRAW" -> 0.35
            else -> -0.8
        }

        var futureMax = 0.0
        for (i in history.indices.reversed()) {
            val (state, action) = history[i]
            val stateObj = qTable.optJSONObject(state) ?: JSONObject()
            val oldQ = stateObj.optDouble(action.toString(), 0.0)
            val target = if (i == history.lastIndex) reward else gamma * futureMax
            val newQ = oldQ + alpha * (target - oldQ)
            stateObj.put(action.toString(), newQ)
            qTable.put(state, stateObj)

            var maxInState = Double.NEGATIVE_INFINITY
            val keys = stateObj.keys()
            while (keys.hasNext()) {
                val v = stateObj.getDouble(keys.next())
                if (v > maxInState) maxInState = v
            }
            futureMax = if (maxInState == Double.NEGATIVE_INFINITY) 0.0 else maxInState
        }
        history.clear()

        val points = when (result) {
            "AI" -> 20
            "DRAW" -> 8
            else -> 2
        }
        store.addPoints(points)
        store.saveJsonObject(qKey, qTable)
        store.saveInt("ttt_ai_wins", aiWins)
        store.saveInt("ttt_games", gamesPlayed)
        return points
    }
}
