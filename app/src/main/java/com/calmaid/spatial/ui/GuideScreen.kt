package com.calmaid.spatial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.calmaid.spatial.engine.GuideStep
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import kotlinx.coroutines.delay

/**
 * One instruction per view (CalmAid src/components/Flow.tsx): a yes/no question,
 * an action with "Done, next", the CPR coach, or the final "stay with them" screen.
 */
@Composable
fun GuideScreen(
    title: String,
    step: GuideStep,
    questionNumber: Int,
    canGoBack: Boolean,
    onAnswer: (Boolean) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSpeak: (String) -> Unit,
    onOpenTrainer: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row {
            Text(title, style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary)
            Spacer(Modifier.weight(1f))
            Text(
                when (step.kind) {
                    GuideStep.Kind.QUESTION -> if (questionNumber <= 2) "Question $questionNumber of max. 2" else "Check again"
                    GuideStep.Kind.STEP -> "Do this now"
                    GuideStep.Kind.CPR -> "Follow the beat: 110 pushes a minute"
                    GuideStep.Kind.DONE -> "Last step"
                },
                style = PicoTheme.typography.labelLarge,
                color = AppColors.primary,
            )
        }

        if (step.kind == GuideStep.Kind.CPR) {
            CprCoach(step = step, onSpeak = onSpeak, onOpenTrainer = onOpenTrainer, onDone = onHome, modifier = Modifier.weight(1f))
        } else {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(step.text, style = PicoTheme.typography.displayMedium, modifier = Modifier.semantics { heading() })
                step.detail?.let {
                    Text(it, style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelSecondary)
                }
                if (step.call) CallReminder()
                step.timerSec?.let { StepTimer(seconds = it, key = step.text) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onHome, size = ButtonDefaults.Regular) { Text("Home") }
            if (canGoBack) Button(onClick = onBack, size = ButtonDefaults.Regular) { Text("Back") }
            Button(onClick = { onSpeak(listOfNotNull(step.text, step.detail).joinToString(" ")) }, size = ButtonDefaults.Regular) {
                Text("Read aloud")
            }
            Spacer(Modifier.weight(1f))
            when (step.kind) {
                GuideStep.Kind.QUESTION -> {
                    BigAnswer("No", AppColors.no) { onAnswer(false) }
                    BigAnswer("Yes", AppColors.yes) { onAnswer(true) }
                }
                GuideStep.Kind.STEP -> BigAnswer("Done, next", AppColors.primary, AppColors.primaryInk, onNext)
                GuideStep.Kind.DONE -> BigAnswer("Finish", AppColors.primary, AppColors.primaryInk, onHome)
                GuideStep.Kind.CPR -> Unit
            }
        }
    }
}

@Composable
private fun BigAnswer(label: String, color: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color = AppColors.onStrong, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        size = ButtonDefaults.Max,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = content),
    ) { Text(label) }
}

@Composable
private fun CallReminder() {
    Text(
        "Call 112 / your local emergency number now. Put the phone on speaker.",
        style = PicoTheme.typography.titleMedium,
        color = AppColors.onStrong,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.call)
            .padding(horizontal = 18.dp, vertical = 12.dp),
    )
}

/** Countdown for steps where time matters (20 min cooling, 10 min pressure). */
@Composable
private fun StepTimer(seconds: Int, key: String) {
    var left by remember(key) { mutableIntStateOf(seconds) }
    var running by remember(key) { mutableStateOf(false) }
    LaunchedEffect(running, key) {
        while (running && left > 0) {
            delay(1000)
            left -= 1
        }
        if (left == 0) running = false
    }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(
            "%d:%02d".format(left / 60, left % 60),
            style = PicoTheme.typography.displayMedium,
            color = if (left == 0) AppColors.primary else PicoTheme.colorScheme.labelPrimary,
        )
        when {
            left == 0 -> Text("Time is up.", style = PicoTheme.typography.titleMedium)
            running -> Button(onClick = { running = false }, size = ButtonDefaults.Regular) { Text("Pause timer") }
            else -> Button(onClick = { running = true }, size = ButtonDefaults.Regular) {
                Text(if (left == seconds) "Start timer" else "Resume timer")
            }
        }
    }
}
