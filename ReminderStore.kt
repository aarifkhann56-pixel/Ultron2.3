package com.ultron.ai.engines

import android.content.Context

class ReminderStore(context: Context) {
    private val prefs = context.getSharedPreferences("ultron_reminders", Context.MODE_PRIVATE)

    fun add(text: String): String {
        val id = "reminder_" + System.currentTimeMillis()
        prefs.edit().putString(id, text).apply()
        return id
    }

    fun all(): List<String> = prefs.all
        .filterKeys { it.startsWith("reminder_") }
        .toSortedMap()
        .values.mapNotNull { it as? String }

    fun delete(id: String) { prefs.edit().remove(id).apply() }
}
