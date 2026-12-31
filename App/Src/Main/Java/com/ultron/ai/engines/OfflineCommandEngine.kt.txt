package com.ultron.ai.engines

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OfflineCommandEngine {
    fun run(context: Context, rawCommand: String): String {
        val command = rawCommand.trim().lowercase(Locale.ROOT)
        return when {
            command.contains("time") || command.contains("समय") ->
                "Current time: " + SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            command.contains("date") || command.contains("तारीख") ->
                "Today: " + SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date())
            command.contains("system check") || command.contains("system check") ->
                SystemDoctor.report(context)
            command.contains("help") || command.contains("मदद") ->
                "Offline commands: time, date, system check, help."
            else -> "Offline command not recognized. Say help for supported commands."
        }
    }
}
