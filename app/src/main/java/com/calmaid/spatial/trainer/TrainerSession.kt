package com.calmaid.spatial.trainer

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.calmaid.spatial.learn.Learn

/**
 * State shared by the two windows of the trainer: the 3D volume (mannequin) and the
 * control panel on the main window. Compose snapshot state, so both windows recompose.
 */
object TrainerSession {
    /** True while the 3D volume is open; the main panel then shows the trainer controls. */
    var open by mutableStateOf(false)
    var beatOn by mutableStateOf(false)
    /** Beat counter, written by the metronome running in the volume. */
    var beat by mutableIntStateOf(0)
    var pushes by mutableIntStateOf(0)
        private set
    /** Increments on every push so the volume can animate the chest. */
    var pushTick by mutableIntStateOf(0)
        private set
    var rate by mutableStateOf<Int?>(null)
        private set
    /** Rhythm challenge: push intervals counted, and how many were at 100–120 / min. */
    var rhythmTotal by mutableIntStateOf(0)
        private set
    var rhythmHits by mutableIntStateOf(0)
        private set
    private val pushTimes = mutableListOf<Long>()

    fun push(now: Long = SystemClock.elapsedRealtime()) {
        val gap = pushTimes.lastOrNull()?.let { now - it }
        if (gap != null && gap <= 2000) {
            rhythmTotal += 1
            if (Learn.inRhythm(gap)) rhythmHits += 1
        }
        if (gap != null && gap > 2000) pushTimes.clear() // new set
        pushTimes += now
        if (pushTimes.size > 12) pushTimes.removeAt(0)
        pushes += 1
        pushTick += 1
        rate = pushRate(pushTimes)
    }

    fun reset() {
        pushes = 0
        rhythmTotal = 0
        rhythmHits = 0
        pushTimes.clear()
        rate = null
    }

    fun toggleBeat() {
        beatOn = !beatOn
        if (!beatOn) beat = 0
    }

    fun closed() {
        open = false
        beatOn = false
        beat = 0
    }
}
