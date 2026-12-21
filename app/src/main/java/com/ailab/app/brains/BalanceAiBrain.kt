package com.ailab.app.brains

import com.ailab.app.data.AiMemoryStore
import org.json.JSONObject
import kotlin.math.abs
import kotlin.random.Random

class BalanceAiBrain(private val store: AiMemoryStore) {
    private val qKey = "balance_q_table"
    private val qTable: JSONObject = store.getJsonObject(qKey)

    var bestStreakSec: Int = store.getInt("balance_best_sec", 0)
        private set
    var episodes: Int = store.getInt("balance_episodes", 0)
        private set

    fun qStateCount(): Int = qTable.length()

    // Discretize state: angle (rad), angular velocity, position offset (-1..1)
    fun encodeState(angle: Float, angVel: Float, offset: Float): String {
        val aBin = (angle * 10f).toInt().coerceIn(-6, 6)
        val vBin = (angVel * 3f).toInt().coerceIn(-4, 4)
        val pBin = (offset * 4f).toInt().coerceIn(-3, 3)
        return "$aBin:$vBin:$pBin"
    }

    // Action: -1 = geser kiri, 0 = diam, 1 = geser kanan
    fun chooseAction(state: String): Int {
        val epsilon = (0.30 - (episodes * 0.008)).coerceAtLeast(0.03)
        if (Random.nextFloat() < epsilon) return listOf(-1, 0, 1).random()

        val obj = qTable.optJSONObject(state) ?: return heuristicallySafeAction(state)
        var bestAction = 0
        var bestVal = Double.NEGATIVE_INFINITY
        for (a in listOf(-1, 0, 1)) {
            val v = obj.optDouble(a.toString(), 0.0)
            if (v > bestVal) {
                bestVal = v
                bestAction = a
            }
        }
        return if (bestVal == 0.0) heuristicallySafeAction(state) else bestAction
    }

    private fun heuristicallySafeAction(state: String): Int {
        val parts = state.split(":")
        val aBin = parts.getOrNull(0)?.toIntOrNull() ?: 0
        return when {
            aBin > 0 -> 1
            aBin < 0 -> -1
            else -> 0
        }
    }

    fun learn(state: String, action: Int, reward: Double, nextState: String) {
        val stateObj = qTable.optJSONObject(state) ?: JSONObject()
        val oldQ = stateObj.optDouble(action.toString(), 0.0)

        val nextObj = qTable.optJSONObject(nextState)
        var maxNext = 0.0
        if (nextObj != null) {
            for (a in listOf(-1, 0, 1)) {
                maxNext = maxOf(maxNext, nextObj.optDouble(a.toString(), 0.0))
            }
        }
        val alpha = 0.25
        val gamma = 0.90
        val newQ = oldQ + alpha * (reward + gamma * maxNext - oldQ)
        stateObj.put(action.toString(), newQ)
        qTable.put(state, stateObj)
    }

    fun saveEpisode(durationSec: Int, earnedPoints: Int) {
        episodes++
        if (durationSec > bestStreakSec) bestStreakSec = durationSec
        store.addPoints(earnedPoints)
        store.saveJsonObject(qKey, qTable)
        store.saveInt("balance_best_sec", bestStreakSec)
        store.saveInt("balance_episodes", episodes)
    }
}
