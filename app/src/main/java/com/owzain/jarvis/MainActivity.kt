package com.owzain.jarvis

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var output: TextView
    private lateinit var input: EditText
    private var tts: TextToSpeech? = null
    private val speechRequest = 4107

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUi()
    }

    override fun onInit(statusCode: Int) {
        tts?.language = Locale("en", "PK")
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(0xFF08111F.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        val title = TextView(this).apply {
            text = "OWZAIN JARVIS"
            textSize = 27f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        content.addView(title, params())
        val subtitle = TextView(this).apply {
            text = "PERSONAL ANDROID OPERATOR"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(0xFF83A8D8.toInt())
        }
        content.addView(subtitle, params())
        status = TextView(this).apply {
            text = "Ready • Local command engine"
            textSize = 14f
            setTextColor(0xFF9DB5D0.toInt())
            setPadding(0, 24, 0, 18)
        }
        content.addView(status, params())

        addButton(content, "ENABLE ACCESSIBILITY CONTROL") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        addButton(content, "ENABLE NOTIFICATION ACCESS") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        addButton(content, "VOICE COMMAND") {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-PK")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a JARVIS command")
            }
            try { startActivityForResult(intent, speechRequest) }
            catch (_: Exception) { show("Speech recognition is unavailable on this device.") }
        }

        input = EditText(this).apply {
            hint = "Try: open YouTube, call 03..., back, tap Search"
            setHintTextColor(0xFF8296AF.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(18, 12, 18, 12)
        }
        content.addView(input, params())
        addButton(content, "EXECUTE COMMAND") { runCommand(input.text.toString()) }
        addButton(content, "SHOW RECENT NOTIFICATIONS") { showNotifications() }
        addButton(content, "CHECK ACCESS STATUS") { updateStatus() }

        output = TextView(this).apply {
            text = "JARVIS output will appear here."
            textSize = 15f
            setTextColor(0xFFE5EDF7.toInt())
            setPadding(0, 24, 0, 24)
        }
        content.addView(output, params())
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        updateStatus()
    }

    private fun params() = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
        bottomMargin = 12
    }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            setOnClickListener { action() }
        }
        parent.addView(button, params())
    }

    private fun runCommand(raw: String) {
        val command = raw.trim()
        if (command.isBlank()) return
        val normalized = command.lowercase(Locale.ROOT)

        when {
            normalized.startsWith("call ") -> {
                val number = command.substringAfter(" ").filter { it.isDigit() || it == '+' }
                if (number.isBlank()) show("Give me a phone number.")
                else {
                    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
                    show("Dialer opened. You must confirm the call.")
                }
            }
            normalized.startsWith("open ") -> openApp(command.substringAfter(" ").trim())
            normalized in listOf("back", "home", "notifications", "quick settings", "scroll down", "scroll up") ||
                normalized.startsWith("tap ") -> {
                val service = JarvisAccessibilityService.instance
                show(service?.execute(normalized) ?: "Enable OWZAIN JARVIS Accessibility in Android Settings first.")
            }
            else -> show("I can open apps, prepare calls, and perform supported screen actions. This build uses a local command engine; no cloud AI key is configured.")
        }
    }

    private fun openApp(name: String) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val matches = packageManager.queryIntentActivities(intent, 0)
        val match = matches.firstOrNull { it.loadLabel(packageManager).toString().equals(name, true) }
            ?: matches.firstOrNull { it.loadLabel(packageManager).toString().contains(name, true) }
        val launch = match?.let { packageManager.getLaunchIntentForPackage(it.activityInfo.packageName) }
        if (launch != null) {
            startActivity(launch)
            show("Opening ${match.loadLabel(packageManager)}.")
        } else show("I couldn't find an installed app matching $name.")
    }

    private fun showNotifications() {
        val text = getSharedPreferences("jarvis_local", MODE_PRIVATE)
            .getString("recent_notifications", "").orEmpty()
        show(if (text.isBlank()) "No notifications captured yet. Enable Notification Access first." else text)
    }

    private fun updateStatus() {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_accessibility_services").orEmpty()
            .contains(packageName)
        status.text = "Accessibility: ${if (enabled) "enabled" else "off"} • Notification access: open settings to verify"
    }

    private fun show(message: String) {
        output.text = message
        tts?.speak(message.take(500), TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
        Toast.makeText(this, message.take(100), Toast.LENGTH_SHORT).show()
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == speechRequest && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            input.setText(spoken)
            runCommand(spoken)
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
