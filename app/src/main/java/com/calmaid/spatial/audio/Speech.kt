package com.calmaid.spatial.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.util.Log
import org.json.JSONObject
import java.util.Locale

/**
 * Reads each guide step aloud, like CalmAid's useSpeech hook (Web Speech API in the original).
 *
 * 1. Pre-recorded offline clips (assets/voice, made with tools/generate-voice.py) for every
 *    protocol line: same calm voice on every headset, no network, no TTS engine needed.
 * 2. Android TextToSpeech for anything not pre-recorded, if the device has an engine.
 *    (The PICO emulator image has none; then the text simply stays on screen.)
 */
class Speech(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private val clips: Map<String, String> = loadIndex(appContext)
    private val tts = TextToSpeech(appContext, this)
    private var ttsReady = false
    private var player: MediaPlayer? = null

    var enabled: Boolean = true
        set(value) {
            field = value
            if (!value) stop()
        }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            Log.i(TAG, "No TextToSpeech engine (status=$status); using recorded clips only")
            return
        }
        val lang = tts.setLanguage(Locale.US)
        ttsReady = lang != TextToSpeech.LANG_MISSING_DATA && lang != TextToSpeech.LANG_NOT_SUPPORTED
        tts.setSpeechRate(0.95f)
    }

    fun speak(text: String) {
        if (!enabled || text.isBlank()) return
        stop()
        val clip = clips[text]
        when {
            clip != null -> playClip(clip)
            ttsReady -> tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "calmaid-step")
            else -> Log.i(TAG, "No voice for: $text")
        }
    }

    private fun playClip(file: String) {
        try {
            appContext.assets.openFd("voice/$file").use { fd ->
                player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build(),
                    )
                    setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                    setOnCompletionListener { it.release(); if (player === it) player = null }
                    prepare()
                    start()
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not play voice clip $file", e)
        }
    }

    fun stop() {
        player?.let { runCatching { it.stop() }; it.release() }
        player = null
        if (ttsReady) tts.stop()
    }

    fun shutdown() {
        stop()
        tts.shutdown()
    }

    companion object {
        private const val TAG = "CalmAidSpeech"

        fun loadIndex(context: Context): Map<String, String> = try {
            val json = JSONObject(context.assets.open("voice/index.json").bufferedReader().use { it.readText() })
            json.keys().asSequence().associateWith { json.getString(it) }
        } catch (e: Exception) {
            Log.w(TAG, "No voice index", e)
            emptyMap()
        }
    }
}
