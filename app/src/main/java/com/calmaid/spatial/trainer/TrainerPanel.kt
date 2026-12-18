package com.calmaid.spatial.trainer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.calmaid.spatial.ui.AppColors
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

/** Controls of the 3D CPR trainer, shown on the main panel while the volume is open. */
@Composable
fun TrainerPanel(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val s = TrainerSession
    val good = s.rate?.let { it in 100..120 } == true
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("CPR trainer", style = PicoTheme.typography.headlineMedium)
        Text(
            "Heel of your hand on the red mark: center of the chest, lower half of the breastbone. " +
                "Push 5–6 cm deep, let the chest come all the way up.",
            style = PicoTheme.typography.titleMedium,
            color = PicoTheme.colorScheme.labelSecondary,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Beat dot: flashes with the metronome.
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(
                    if (s.beatOn && s.beat % 2 == 1) AppColors.danger else AppColors.danger.copy(alpha = 0.25f),
                ),
            )
            Spacer(Modifier.width(20.dp))
            Column(Modifier.weight(1f)) {
                Text("${s.pushes} pushes", style = PicoTheme.typography.displaySmall)
                Text(
                    rateFeedback(s.rate) + (s.rate?.let { "  ·  $it / min" } ?: ""),
                    style = PicoTheme.typography.headlineSmall,
                    color = if (good) AppColors.primary else AppColors.danger,
                )
            }
        }
        Text(
            "Tap the chest of the mannequin in time with the beat, or use Push.",
            style = PicoTheme.typography.bodyLarge,
            color = PicoTheme.colorScheme.labelSecondary,
        )
        Spacer(Modifier.weight(1f))
        Button(
                onClick = s::toggleBeat,
                size = ButtonDefaults.Max,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.danger, contentColor = AppColors.onStrong),
            ) { Text(if (s.beatOn) "Stop the beat" else "Start the beat (110 / min)") }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { s.push() }, size = ButtonDefaults.Max) { Text("Push") }
            Button(onClick = s::reset, size = ButtonDefaults.Max) { Text("Reset") }
        }
        Button(onClick = onClose, size = ButtonDefaults.Max) { Text("Close trainer") }
    }
    // The mannequin itself, popping out of the panel toward the user.
    MannequinView(Modifier.weight(1.1f).fillMaxHeight())
    }
}
