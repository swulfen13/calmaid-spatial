package com.calmaid.spatial.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

/**
 * Reads each guide step aloud, like CalmAid's useSpeech hook (Web Speech API in the original).
 * Uses the on-device Android TextToSpeech engine, fully offline. If the device has no
 * TTS engine, speaking is silently skipped and the text stays on screen.
 */
class Speech(context: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var pending: String? = null

    var enabled: Boolean = true
        set(value) {
            field = value
            if (!value) stop()
        }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            Log.w(TAG, "TextToSpeech unavailable (status=$status); continuing without voice")
            return
        }
        val lang = tts.setLanguage(Locale.US)
        ready = lang != TextToSpeech.LANG_MISSING_DATA && lang != TextToSpeech.LANG_NOT_SUPPORTED
        tts.setSpeechRate(0.95f)
        if (!ready) Log.w(TAG, "English TTS voice not available (result=$lang)")
        pending?.let { speak(it) }
        pending = null
    }

    fun speak(text: String) {
        if (!enabled || text.isBlank()) return
        if (!ready) {
            pending = text
            return
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "calmaid-step")
    }

    fun stop() {
        pending = null
        if (ready) tts.stop()
    }

    fun shutdown() {
        tts.shutdown()
    }

    private companion object {
        const val TAG = "CalmAidSpeech"
    }
}
