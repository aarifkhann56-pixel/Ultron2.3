package com.ultron.ai.engines

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class UltronNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val text = extras.getCharSequence("android.text")?.toString().orEmpty()
        // Never log title or text: they can contain OTPs and private messages.
        ActionHistory.add("Notification from ${sbn.packageName} (${title.length + text.length} chars)")
    }
}
