package com.focusguard.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Best-effort prototype only. Accessibility text varies by app version and language.
 * This is not tamper-proof and does not guarantee detection of every Shorts route.
 */
class GuardAccessibilityService : AccessibilityService() {
    private var lastLaunch = 0L
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        val now = System.currentTimeMillis()
        if (now - lastLaunch < 1800) return
        val instagram = pkg == "com.instagram.android"
        val youtube = pkg == "com.google.android.youtube"
        val shorts = youtube && containsShortsSignal(rootInActiveWindow, 0)
        if (instagram || shorts) {
            lastLaunch = now
            val intent = Intent(this, BlockNoticeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.putExtra("reason", if (instagram) "Instagram is blocked" else "YouTube Shorts are blocked")
            startActivity(intent)
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }
    private fun containsShortsSignal(node: AccessibilityNodeInfo?, depth:Int): Boolean {
        if (node == null || depth > 12) return false
        val text = (node.text?.toString() ?: "") + " " + (node.contentDescription?.toString() ?: "")
        if (text.contains("Shorts", true) || text.contains("Short video", true)) return true
        for (i in 0 until node.childCount) if (containsShortsSignal(node.getChild(i), depth+1)) return true
        return false
    }
    override fun onInterrupt() {}
}
