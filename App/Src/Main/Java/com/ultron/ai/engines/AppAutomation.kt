package com.ultron.ai.engines

import android.content.Context
import android.content.Intent

object AppAutomation {
    fun openApp(context: Context, packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            ActionHistory.add("Opened app: $packageName")
            true
        } catch (_: Exception) { false }
    }
}
