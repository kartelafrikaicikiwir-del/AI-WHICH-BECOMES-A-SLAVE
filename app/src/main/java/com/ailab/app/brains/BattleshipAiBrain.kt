package com.ailab.app.brains

import com.ailab.app.data.AiMemoryStore

class BattleshipAiBrain(private val store: AiMemoryStore, val size: Int = 6) {
    private val heatmapKey = "battleship_heatmap"
    val heatmap: Array<IntArray> = store.getIntMatrix(heatmapKey, size)
    private val targetQueue = ArrayDeque<Pair<Int, Int>>()

    fun resetRound() {
        targetQueue.clear()
    }

    fun chooseShot(aiShots: Array<IntArray>): Pair<Int, Int> {
        // Prioritas 1: Tembak sekeliling target yang baru kena (Hunt & Target)
        while (targetQueue.isNotEmpty()) {
            val next = targetQueue.removeFirst()
            if (next.first in 0 until size && next.second in 0 until size && aiShots[next.first][next.second] == 0) {
                return next
            }
        }

        // Prioritas 2: Gunakan Heatmap posisi favorit user
        var bestR = 0
        var bestC = 0
        var bestScore = -1
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (aiShots[r][c] == 0) {
                    val score = heatmap[r][c]
                    if (score > bestScore) {
                        bestScore = score
                        bestR = r
                        bestC = c
                    }
                }
            }
        }
        return bestR to bestC
    }

    fun recordOutcome(r: Int, c: Int, hit: Boolean) {
        if (hit) {
            heatmap[r][c] += 2
            store.saveIntMatrix(heatmapKey, heatmap)
            store.addPoints(10)
            val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
            for ((dr, dc) in dirs) {
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until size && nc in 0 until size) {
                    targetQueue.addLast(nr to nc)
                }
            }
        }
    }

    fun saveUserShipLayout(ships: Set<Pair<Int, Int>>) {
        for ((r, c) in ships) {
            heatmap[r][c] += 1
        }
        store.saveIntMatrix(heatmapKey, heatmap)
    }
}
