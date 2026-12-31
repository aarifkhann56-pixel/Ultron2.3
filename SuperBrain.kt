package com.ultron.ai.memory

import android.content.Context
import org.json.JSONArray

class SuperBrain(context: Context) {
    private val prefs = context.getSharedPreferences("ultron_brain", Context.MODE_PRIVATE)
    private val chat = context.getSharedPreferences("ultron_chat", Context.MODE_PRIVATE)
    fun remember(key: String, value: String) { prefs.edit().putString(key, value).apply() }
    fun recall(key: String): String? = prefs.getString(key, null)
    fun forget(key: String) { prefs.edit().remove(key).apply() }
    fun allKeys(): Set<String> = prefs.all.keys
    fun clear() { prefs.edit().clear().apply() }
    fun notes(): List<String> = allKeys().sorted().mapNotNull { recall(it) }

    /** Saved chat as (role, text); roles are "user" and "model". */
    fun history(): List<Pair<String, String>> {
        val a = JSONArray(chat.getString("turns", null) ?: "[]")
        return (0 until a.length()).map { a.getJSONArray(it).let { t -> t.getString(0) to t.getString(1) } }
    }
    fun addTurn(question: String, answer: String) {
        val turns = (history() + ("user" to question) + ("model" to answer)).takeLast(20)
        val a = JSONArray()
        turns.forEach { a.put(JSONArray().put(it.first).put(it.second)) }
        chat.edit().putString("turns", a.toString()).apply()
    }
    fun clearHistory() { chat.edit().clear().apply() }
}
