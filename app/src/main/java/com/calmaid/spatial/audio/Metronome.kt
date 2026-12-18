package com.calmaid.spatial.audio

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import android.util.Log
import kotlinx.coroutines.delay

/**
 * CPR metronome at 110 beats per minute (CalmAid src/hooks/useMetronome.ts).
 * Beats are scheduled against an absolute clock, so the rhythm does not drift
 * when a frame or a click takes a little longer.
 */
class Metronome(val bpm: Int = 110) {
    private val tone: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 85)
    } catch (e: RuntimeException) {
        Log.w("CalmAidMetronome", "No tone generator, visual beat only", e)
        null
    }

    var sound: Boolean = true

    val intervalMs: Long get() = 60_000L / bpm

    /**
     * Runs until the calling coroutine is cancelled. [onBeat] receives the 1-based beat number.
     * Every 30th beat gets a higher accent tone (30 compressions = one CPR cycle).
     */
    suspend fun run(onBeat: (Int) -> Unit) {
        val start = SystemClock.elapsedRealtime()
        var n = 0
        while (true) {
            val due = start + n * intervalMs
            val wait = due - SystemClock.elapsedRealtime()
            if (wait > 0) delay(wait)
            n += 1
            if (sound) {
                tone?.startTone(
                    if (n % 30 == 1) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP,
                    60,
                )
            }
            onBeat(n)
        }
    }

    fun release() {
        tone?.release()
    }
}
