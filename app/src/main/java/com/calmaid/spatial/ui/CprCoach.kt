package com.calmaid.spatial.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.calmaid.spatial.audio.Metronome
import com.calmaid.spatial.engine.GuideStep
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

internal val ENCOURAGE = listOf(
    "Keep going. You are doing great.",
    "Push hard and fast. Follow the beat.",
    "Let the chest come all the way up.",
    "If someone can help, switch every two minutes.",
)

/** Hands-only CPR coach: pulse + metronome at 110 / min (CalmAid src/components/Cpr.tsx). */
@Composable
fun CprCoach(
    step: GuideStep,
    onSpeak: (String) -> Unit,
    onOpenTrainer: (() -> Unit)?,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val metronome = remember { Metronome(110) }
    DisposableEffect(Unit) { onDispose { metronome.release() } }
    var running by remember { mutableStateOf(false) }
    var beat by remember { mutableIntStateOf(0) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var elapsed by remember { mutableIntStateOf(0) }
    var sound by remember { mutableStateOf(true) }
    val pulse = remember { Animatable(1f) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        startedAt = System.currentTimeMillis()
        metronome.run { n ->
            beat = n
            val secs = ((System.currentTimeMillis() - startedAt) / 1000).toInt()
            if (secs != elapsed) {
                elapsed = secs
                if (secs > 0 && secs % 30 == 0) onSpeak(ENCOURAGE[(secs / 30 - 1) % ENCOURAGE.size])
            }
        }
    }
    LaunchedEffect(beat) {
        if (beat == 0) return@LaunchedEffect
        pulse.snapTo(1.18f)
        pulse.animateTo(1f, tween((metronome.intervalMs * 0.8).toInt()))
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(step.text, style = PicoTheme.typography.displaySmall)
        step.detail?.let { Text(it, style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelSecondary) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            Box(
                Modifier.size(150.dp).scale(if (running) pulse.value else 1f).clip(CircleShape)
                    .background(if (running) AppColors.danger else PicoTheme.colorScheme.fillTertiary),
                contentAlignment = Alignment.Center,
            ) {
                Text(if (running) "PUSH" else "110 / min", style = PicoTheme.typography.headlineMedium, color = AppColors.onStrong)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (running) {
                    Text("%d:%02d   ·   %d pushes".format(elapsed / 60, elapsed % 60, beat), style = PicoTheme.typography.headlineSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { sound = !sound; metronome.sound = sound }, size = ButtonDefaults.Regular) {
                            Text(if (sound) "Mute beat" else "Beat sound on")
                        }
                        Button(onClick = { running = false; onDone() }, size = ButtonDefaults.Regular) { Text("Help took over") }
                    }
                } else {
                    Button(
                        onClick = { beat = 0; elapsed = 0; running = true },
                        size = ButtonDefaults.Max,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.danger, contentColor = AppColors.onStrong),
                    ) { Text("Start the beat") }
                    if (onOpenTrainer != null) Button(onClick = onOpenTrainer, size = ButtonDefaults.Regular) { Text("Show hand position in 3D") }
                }
            }
        }
        Text(
            "Defibrillator arrived? Turn it on and follow its voice. Keep pushing until it tells you to stop.",
            style = PicoTheme.typography.bodyMedium,
            color = PicoTheme.colorScheme.labelSecondary,
        )
    }
}
