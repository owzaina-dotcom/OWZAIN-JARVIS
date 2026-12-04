package com.owzain.jarvis

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class JarvisNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val body = extras.getCharSequence("android.text")?.toString().orEmpty()
        if (title.isBlank() && body.isBlank()) return

        val prefs = getSharedPreferences("jarvis_local", MODE_PRIVATE)
        val previous = prefs.getString("recent_notifications", "").orEmpty()
        val entry = "${System.currentTimeMillis()}| ${sbn.packageName}: $title — $body"
        val updated = (listOf(entry) + previous.lines().filter { it.isNotBlank() }).take(20).joinToString("\n")
        prefs.edit().putString("recent_notifications", updated).apply()
    }
}
