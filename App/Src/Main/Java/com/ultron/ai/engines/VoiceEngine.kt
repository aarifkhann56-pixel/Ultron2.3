package com.ultron.ai.engines

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceEngine(context: Context) {
    private var tts: TextToSpeech? = null
    @Volatile private var ready = false
    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) tts?.language = Locale("hi", "IN")
        }
    }
    fun speak(text: String) {
        if (ready) tts?.speak(text.take(3500), TextToSpeech.QUEUE_FLUSH, null, "ULTRON_REPLY")
    }
    fun stop() { tts?.stop() }
    fun shutdown() { tts?.stop(); tts?.shutdown(); tts = null }
}
