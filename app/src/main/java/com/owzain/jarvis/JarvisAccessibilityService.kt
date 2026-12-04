package com.owzain.jarvis

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class JarvisAccessibilityService : AccessibilityService() {
    companion object {
        @Volatile var instance: JarvisAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) { }
    override fun onInterrupt() { }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun execute(command: String): String {
        return when {
            command == "back" -> { performGlobalAction(GLOBAL_ACTION_BACK); "Going back." }
            command == "home" -> { performGlobalAction(GLOBAL_ACTION_HOME); "Going home." }
            command == "notifications" -> { performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS); "Opening notifications." }
            command == "quick settings" -> { performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS); "Opening quick settings." }
            command == "scroll down" -> {
                val root = rootInActiveWindow
                val node = findScrollable(root)
                val ok = node?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) == true
                "Scroll down ${if (ok) "done." else "not available on this screen."}"
            }
            command == "scroll up" -> {
                val root = rootInActiveWindow
                val node = findScrollable(root)
                val ok = node?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) == true
                "Scroll up ${if (ok) "done." else "not available on this screen."}"
            }
            command.startsWith("tap ") -> {
                val target = command.removePrefix("tap ").trim()
                val matches = rootInActiveWindow?.findAccessibilityNodeInfosByText(target).orEmpty()
                val node = matches.firstOrNull()
                val clicked = clickNodeOrParent(node)
                if (clicked) "Tapped $target." else "I couldn't find a tappable item named $target."
            }
            else -> "That screen action is not supported yet."
        }
    }

    private fun findScrollable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isScrollable) return node
        for (i in 0 until node.childCount) {
            val found = findScrollable(node.getChild(i))
            if (found != null) return found
        }
        return null
    }

    private fun clickNodeOrParent(node: AccessibilityNodeInfo?): Boolean {
        if (node == null) return false
        if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
        return clickNodeOrParent(node.parent)
    }
}
