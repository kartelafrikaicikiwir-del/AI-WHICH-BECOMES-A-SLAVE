package com.ailab.app.brains

import com.ailab.app.data.AiMemoryStore
import org.json.JSONObject
import kotlin.random.Random

data class PinRoundResult(
    val secret: String,
    val guess: String,
    val exactMatches: Int,
    val charMatches: Int,
    val rewardEarned: Int,
    val confidence: Float
)

class PinAiBrain(private val store: AiMemoryStore) {
    private val charset = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    private val posFreqKey = "pin_pos_freq"
    private val roundsKey = "pin_rounds"

    private var posWeights: JSONObject = store.getJsonObject(posFreqKey)
    var totalRounds: Int = store.getInt(roundsKey, 0)
        private set

    fun guessAndLearn(secretRaw: String): PinRoundResult {
        val secret = secretRaw.uppercase().filter { it in charset }
        if (secret.isEmpty()) return PinRoundResult("", "", 0, 0, 0, 0f)

        val guessBuilder = StringBuilder()
        var totalConf = 0f

        for (i in secret.indices) {
            val posObj = posWeights.optJSONObject(i.toString())
            if (posObj != null && posObj.length() > 0 && Random.nextFloat() < 0.78f) {
                var sum = 0
                val keys = posObj.keys()
                while (keys.hasNext()) sum += posObj.getInt(keys.next())
                val pick = Random.nextInt(sum.coerceAtLeast(1))
                var running = 0
                var chosen = charset.random()
                var maxWeight = 0
                val keys2 = posObj.keys()
                while (keys2.hasNext()) {
                    val k = keys2.next()
                    val w = posObj.getInt(k)
                    if (w > maxWeight) maxWeight = w
                    running += w
                    if (running > pick) {
                        chosen = k[0]
                        break
                    }
                }
                guessBuilder.append(chosen)
                totalConf += (maxWeight.toFloat() / sum.coerceAtLeast(1))
            } else {
                guessBuilder.append(charset.random())
                totalConf += (1f / charset.length)
            }
        }

        val guess = guessBuilder.toString()
        var exact = 0
        var partial = 0
        for (i in secret.indices) {
            if (guess[i] == secret[i]) exact++
            else if (secret.contains(guess[i])) partial++
        }

        // Update probabilitas posisi dari pola sandi user
        for (i in secret.indices) {
            val key = i.toString()
            val ch = secret[i].toString()
            val posObj = posWeights.optJSONObject(key) ?: JSONObject()
            posObj.put(ch, posObj.optInt(ch, 0) + 2)
            posWeights.put(key, posObj)
        }

        totalRounds++
        val reward = (exact * 15) + (partial * 5) + 2
        store.addPoints(reward)
        store.saveJsonObject(posFreqKey, posWeights)
        store.saveInt(roundsKey, totalRounds)

        return PinRoundResult(
            secret = secret,
            guess = guess,
            exactMatches = exact,
            charMatches = partial,
            rewardEarned = reward,
            confidence = (totalConf / secret.length).coerceIn(0f, 1f)
        )
    }

    fun getTopHint(position: Int): String {
        val posObj = posWeights.optJSONObject(position.toString()) ?: return "-"
        var bestChar = "-"
        var bestVal = 0
        val keys = posObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = posObj.getInt(k)
            if (v > bestVal) {
                bestVal = v
                bestChar = k
            }
        }
        return bestChar
    }
}
