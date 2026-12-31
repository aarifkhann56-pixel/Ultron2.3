package com.ultron.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.content.ActivityNotFoundException
import android.speech.RecognizerIntent
import android.text.InputType
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.ultron.ai.engines.*
import com.ultron.ai.models.ModelEngine
import com.ultron.ai.memory.SuperBrain
import com.ultron.ai.network.GeminiEngine
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var output: TextView
    private lateinit var input: EditText
    private lateinit var apiKey: EditText
    private lateinit var voice: VoiceEngine
    private lateinit var brain: SuperBrain
    private lateinit var sendButton: Button
    private lateinit var dashboard: ScrollView
    private lateinit var chatView: ScrollView
    private val SPEECH = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        voice = VoiceEngine(this)

        brain = SuperBrain(this)
        val red = Color.rgb(255, 55, 65)
        fun button(label: String, action: () -> Unit) = Button(this).apply {
            text = label
            setOnClickListener { action() }
        }
        fun row(vararg views: android.view.View) = LinearLayout(this).apply {
            views.forEach { addView(it, LinearLayout.LayoutParams(0, -2, 1f)) }
        }
        fun field(h: String) = EditText(this).apply {
            hint = h
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }
        fun label() = TextView(this).apply { textSize = 15f; setTextColor(Color.WHITE) }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setBackgroundColor(Color.rgb(5, 8, 18))
        }
        val title = label().apply {
            text = "ULTRON 2.0"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(red)
        }
        val status = label().apply { setPadding(18, 8, 18, 8) }
        fun refresh() {
            status.text = NetworkStatus.report(this) +
                "\nSuper Brain: ${brain.notes().size} notes, ${brain.history().size / 2} chats saved" +
                "\nActive persona: ${ModelEngine.activeModel}"
        }

        val prefs = getSharedPreferences("ultron_settings", MODE_PRIVATE)
        ModelEngine.activeModel = prefs.getString("persona", null) ?: ModelEngine.activeModel
        val model = Spinner(this)
        model.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, ModelEngine.models)
        model.setSelection(ModelEngine.models.indexOf(ModelEngine.activeModel).coerceAtLeast(0))
        model.onItemSelectedListener = ModelEngine.listener { selected ->
            ModelEngine.activeModel = selected
            prefs.edit().putString("persona", selected).apply()
            refresh()
        }

        output = label()
        output.text = "ULTRON: Online." + brain.history().joinToString("") {
            (if (it.first == "user") "\n\nYOU: " else "\nULTRON: ") + it.second
        }
        val scroll = ScrollView(this).apply { setPadding(18, 0, 18, 0); addView(output) }
        fun show(text: String) {
            output.append("\n$text")
            scroll.post { scroll.fullScroll(android.view.View.FOCUS_DOWN) }
        }
        fun reply(text: String) {
            show("ULTRON: $text")
            voice.speak(text)
            refresh()
        }

        input = field("Ask ULTRON...")
        val send = Button(this).apply { text = "Send" }
        send.setOnClickListener {
            val question = input.text.toString().trim()
            if (question.isEmpty() || !send.isEnabled) return@setOnClickListener
            input.text.clear()
            show("\nYOU: $question")
            val lower = question.lowercase()
            val note = listOf("remember ", "yaad rakho ", "याद रखो ").firstOrNull { lower.startsWith(it) }
            if (note != null) {
                brain.remember("note_${System.currentTimeMillis()}", question.substring(note.length))
                reply("Saved in Super Brain.")
                return@setOnClickListener
            }
            if (lower in listOf("time", "date", "system check", "help", "समय", "तारीख", "मदद")) {
                reply(OfflineCommandEngine.run(this, lower))
                return@setOnClickListener
            }
            val key = prefs.getString("gemini_key", "").orEmpty()
            if (key.isBlank()) {
                show("Save your Gemini API key in Dashboard first.")
                return@setOnClickListener
            }
            val system = "You are ${ModelEngine.activeModel}, a personal assistant. Reply briefly in the user's language. " +
                "You cannot control the phone from this chat. Saved notes:\n" + brain.notes().joinToString("\n")
            val history = brain.history()
            send.isEnabled = false
            show("Thinking...")
            executor.execute {
                val answer = GeminiEngine.ask(question, key, system, history)
                runOnUiThread {
                    if (!answer.startsWith("Gemini ")) brain.addTurn(question, answer)
                    send.isEnabled = true
                    ActionHistory.add("Gemini chat request")
                    reply(answer)
                }
            }
        }
        sendButton = send

        val mic = button("Speak") {
            voice.stop()
            try {
                startActivityForResult(
                    Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN"),
                    SPEECH
                )
            } catch (_: ActivityNotFoundException) {
                show("No speech recognition app found. Install or enable the Google app.")
            }
        }

        apiKey = field("Gemini API Key (keep private)").apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        listOf(
            status, model, apiKey,
            button("Save Gemini key") {
                val key = apiKey.text.toString().trim()
                if (key.isNotEmpty()) {
                    prefs.edit().putString("gemini_key", key).apply()
                    apiKey.text.clear()
                    Toast.makeText(this, "Key saved locally", Toast.LENGTH_SHORT).show()
                }
            },
            row(
                button("System doctor") { show(SystemDoctor.report(this)) ; showPanel(false) },
                button("Show memory") { show(brain.notes().joinToString("\n").ifEmpty { "No notes yet." }); showPanel(false) }
            ),
            row(
                button("Voice test") { voice.speak("हाँ सर, ULTRON सुन रहा है।") },
                button("Stop voice") { voice.stop() }
            ),
            row(
                button("Accessibility") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                button("Notification access") {
                    startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                }
            ),
            row(
                button("Enable orb") {
                    if (Settings.canDrawOverlays(this)) startService(Intent(this, OrbService::class.java))
                    else startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                },
                button("Stop orb") { stopService(Intent(this, OrbService::class.java)) }
            ),
            button("Clear chat and memory (hold)") {}.apply {
                setOnLongClickListener {
                    brain.clear(); brain.clearHistory(); output.text = "ULTRON: Memory cleared."; refresh(); true
                }
            }
        ).forEach { panel.addView(it) }

        dashboard = ScrollView(this).apply { addView(panel); visibility = android.view.View.GONE }
        chatView = scroll
        root.addView(title)
        root.addView(button("Dashboard / Chat") { refresh(); showPanel(dashboard.visibility != android.view.View.VISIBLE) })
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(dashboard, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(input)
        root.addView(row(mic, send))
        setContentView(root)
        refresh()
    }

    private fun showPanel(open: Boolean) {
        dashboard.visibility = if (open) android.view.View.VISIBLE else android.view.View.GONE
        chatView.visibility = if (open) android.view.View.GONE else android.view.View.VISIBLE
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != SPEECH || resultCode != RESULT_OK) return
        val heard = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: return
        showPanel(false)
        input.setText(heard)
        sendButton.performClick()
    }

    override fun onDestroy() {
        voice.shutdown()
        executor.shutdown()
        super.onDestroy()
    }
}
