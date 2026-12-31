package com.ultron.ai.engines

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class UltronAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        // Event observation only. No automatic clicks or message sending.
        ActionHistory.add("Accessibility event: ${event.eventType}")
    }
    override fun onInterrupt() {}
}
