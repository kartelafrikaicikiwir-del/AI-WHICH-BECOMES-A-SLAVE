package com.ailab.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class AiMemoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("ai_lab_memory", Context.MODE_PRIVATE)

    var totalPoints: Int
        get() = prefs.getInt("total_points", 0)
        set(value) = prefs.edit().putInt("total_points", value.coerceAtLeast(0)).apply()

    fun addPoints(delta: Int) {
        totalPoints += delta
    }

    fun getAdaptationLevel(): Int = 1 + (totalPoints / 150)

    fun getAdaptationProgress(): Float = ((totalPoints % 150) / 150f).coerceIn(0f, 1f)

    fun getJsonObject(key: String): JSONObject {
        val raw = prefs.getString(key, null) ?: return JSONObject()
        return try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
    }

    fun saveJsonObject(key: String, obj: JSONObject) {
        prefs.edit().putString(key, obj.toString()).apply()
    }

    fun getIntMatrix(key: String, size: Int): Array<IntArray> {
        val matrix = Array(size) { IntArray(size) }
        val raw = prefs.getString(key, null) ?: return matrix
        try {
            val arr = JSONArray(raw)
            for (r in 0 until minOf(size, arr.length())) {
                val rowArr = arr.getJSONArray(r)
                for (c in 0 until minOf(size, rowArr.length())) {
                    matrix[r][c] = rowArr.getInt(c)
                }
            }
        } catch (_: Exception) {}
        return matrix
    }

    fun saveIntMatrix(key: String, matrix: Array<IntArray>) {
        val arr = JSONArray()
        for (row in matrix) {
            val rowArr = JSONArray()
            for (v in row) rowArr.put(v)
            arr.put(rowArr)
        }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    fun getInt(key: String, default: Int = 0): Int = prefs.getInt(key, default)
    fun saveInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()

    fun resetAll() {
        prefs.edit().clear().apply()
    }
}
