package com.pendergrassjonathan.whack_a_mole_final

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ScoreEntry(val name: String, val score: Int)

object Leaderboard {
    private const val PREFS = "leaderboard"
    private const val KEY = "entries"
    private const val MAX_ENTRIES = 5

    fun load(context: Context): List<ScoreEntry> {
        val json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            ScoreEntry(obj.getString("name"), obj.getInt("score"))
        }
    }

    // Adds an entry, keeps only the best scores, saves, and returns the new list.
    fun add(context: Context, entry: ScoreEntry): List<ScoreEntry> {
        val updated = (load(context) + entry)
            .sortedByDescending { it.score }
            .take(MAX_ENTRIES)

        val array = JSONArray()
        updated.forEach {
            array.put(JSONObject().put("name", it.name).put("score", it.score))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, array.toString()).apply()
        return updated
    }
}