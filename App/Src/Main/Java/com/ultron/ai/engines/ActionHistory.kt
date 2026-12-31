package com.ultron.ai.engines

import android.util.Log
import java.util.concurrent.CopyOnWriteArrayList

object ActionHistory {
    private val events = CopyOnWriteArrayList<String>()
    fun add(event: String) {
        val entry = "${System.currentTimeMillis()}: $event"
        events.add(entry)
        if (events.size > 200) events.removeAt(0)
        Log.i("ULTRON_HISTORY", entry)
    }
    fun recent(): List<String> = events.toList()
    fun clear() = events.clear()
}
