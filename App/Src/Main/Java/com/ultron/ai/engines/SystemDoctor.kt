package com.ultron.ai.engines

import android.content.Context
import android.os.Build
import android.os.StatFs
import android.os.Environment

object SystemDoctor {
    fun report(context: Context): String {
        val stat = StatFs(Environment.getDataDirectory().path)
        val freeMb = stat.availableBytes / 1024 / 1024
        val memory = Runtime.getRuntime()
        return """
SYSTEM DOCTOR
Device: ${Build.MANUFACTURER} ${Build.MODEL}
Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})
Free storage: ${freeMb} MB
App package: ${context.packageName}
Runtime free memory: ${memory.freeMemory() / 1024 / 1024} MB
""".trimIndent()
    }
}
