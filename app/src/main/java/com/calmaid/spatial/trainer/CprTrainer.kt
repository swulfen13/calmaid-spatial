package com.calmaid.spatial.trainer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.calmaid.spatial.audio.Metronome
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import kotlinx.coroutines.delay

/** Push-rate feedback from the user's own rhythm (target 100–120, metronome at 110). */
internal fun rateFeedback(perMinute: Int?): String = when {
    perMinute == null -> "Push on the red mark"
    perMinute < 100 -> "Push faster"
    perMinute > 120 -> "A little slower"
    else -> "Good rhythm"
}

/** Rate from the last few push timestamps (ms), or null with fewer than 3 pushes. */
internal fun pushRate(times: List<Long>): Int? {
    if (times.size < 3) return null
    val recent = times.takeLast(6)
    val avg = (recent.last() - recent.first()).toDouble() / (recent.size - 1)
    return if (avg <= 0) null else (60_000 / avg).toInt()
}

/**
 * The 3D practice mannequin, rendered with real depth inside the panel.
 * Hand position marked on the breastbone, ring pulsing with the 110 / min metronome,
 * chest compresses on every push (tap the chest with ray / pinch, or Push on the panel).
 * The readable controls sit next to it ([TrainerPanel]).
 */
@Composable
fun MannequinView(
    modifier: Modifier = Modifier,
    /** Learn mode: show the quiz spots instead of the hand marker; tapping one reports its id. */
    onSpot: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val scene = remember { MannequinScene() }
    val metronome = remember { Metronome(110) }
    val pulse = remember { Animatable(0f) }
    DisposableEffect(Unit) {
        onDispose {
            TrainerSession.closed()
            metronome.release()
            scene.destroy()
        }
    }

    val beatOn = TrainerSession.beatOn
    LaunchedEffect(beatOn) {
        if (beatOn) metronome.run { TrainerSession.beat = it } else scene.setPulse(0f)
    }
    val beat = TrainerSession.beat
    LaunchedEffect(beat) {
        if (beat == 0) return@LaunchedEffect
        pulse.snapTo(1f)
        pulse.animateTo(0f, tween((metronome.intervalMs * 0.85).toInt())) { scene.setPulse(value) }
    }
    val tick = TrainerSession.pushTick
    LaunchedEffect(tick) {
        if (tick == 0) return@LaunchedEffect
        scene.setCompression(0.025f) // ~5 cm on a real chest, scaled to the model
        delay(140)
        scene.setCompression(0f)
    }

    var input = modifier.fillMaxSize()
    if (onSpot == null) {
        input = input.pointerInput(context) {
            detectSpatialTapGesture(context, targetedToEntity = TargetEntity.any { scene.owns(it, scene.chest) }) {
                TrainerSession.push()
            }
        }
    } else {
        for (id in MannequinScene.SPOT_IDS) {
            input = input.pointerInput(context, id) {
                detectSpatialTapGesture(context, targetedToEntity = TargetEntity.any { e -> scene.spots[id]?.let { scene.owns(e, it) } == true }) {
                    onSpot(id)
                }
            }
        }
    }
    SpatialView(
        modifier = input,
        initial = { content, _ ->
            content.addEntity(scene.build())
            if (onSpot != null) scene.showSpots(true)
        },
    )
}
