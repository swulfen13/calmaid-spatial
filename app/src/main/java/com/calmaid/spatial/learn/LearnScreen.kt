package com.calmaid.spatial.learn

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.calmaid.spatial.trainer.MannequinView
import com.calmaid.spatial.trainer.TrainerSession
import com.calmaid.spatial.ui.AppColors
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import kotlinx.coroutines.delay

/** Learn mode light: list of the five exercises, then one exercise at a time. */
@Composable
fun LearnScreen(done: Set<String>, onDone: (String) -> Unit, onHome: () -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf<Exercise?>(null) }
    val ex = open
    if (ex == null) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Learn: the first minutes", style = PicoTheme.typography.headlineMedium)
            Text(
                "Five short exercises: check, call, push. ${done.size} of ${Learn.EXERCISES.size} done.",
                style = PicoTheme.typography.bodyLarge,
                color = PicoTheme.colorScheme.labelSecondary,
            )
            Learn.EXERCISES.forEachIndexed { i, e ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${i + 1}. ${e.title}" + if (e.id in done) "  ✓" else "",
                        style = PicoTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Button(onClick = { open = e }, size = ButtonDefaults.Regular) {
                        Text(if (e.id in done) "Again: ${e.title}" else "Start: ${e.title}")
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = onHome, size = ButtonDefaults.Regular) { Text("Home") }
        }
        return
    }
    val finish = { onDone(ex.id); open = null }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(ex.kicker, style = PicoTheme.typography.labelLarge, color = AppColors.primary)
        when (ex) {
            is OrderExercise -> OrderView(ex, finish, Modifier.weight(1f))
            is MythFactExercise -> MythFactView(ex, finish, Modifier.weight(1f))
            is QuizExercise -> QuizView(ex, finish, Modifier.weight(1f))
            is TapExercise -> TapView(ex, finish, Modifier.weight(1f))
            is RhythmExercise -> RhythmView(ex, finish, Modifier.weight(1f))
        }
        Button(onClick = { open = null }, size = ButtonDefaults.Regular) { Text("Back to exercises") }
    }
}

@Composable
private fun Feedback(good: Boolean, text: String) {
    Text(
        (if (good) "Correct. " else "Not quite. ") + text,
        style = PicoTheme.typography.titleMedium,
        color = if (good) AppColors.primary else AppColors.danger,
    )
}

@Composable
private fun OrderView(ex: OrderExercise, onFinish: () -> Unit, modifier: Modifier) {
    // Fixed shuffle so the order is never the answer itself.
    val pool = remember(ex) { ex.steps.indices.map { ex.steps[(it * 3 + 2) % ex.steps.size] } }
    val placed = remember(ex) { mutableStateListOf<String>() }
    var wrong by remember(ex) { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(ex.prompt, style = PicoTheme.typography.headlineSmall)
        placed.forEachIndexed { i, s -> Text("${i + 1}. $s", style = PicoTheme.typography.titleMedium, color = AppColors.primary) }
        if (placed.size < ex.steps.size) {
            Text("Tap the next step…", style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pool.filter { it !in placed }.forEach { s ->
                    Button(onClick = {
                        if (Learn.isNextStep(ex, placed.size, s)) { placed += s; wrong = false } else wrong = true
                    }, size = ButtonDefaults.Regular) { Text(s) }
                }
            }
            if (wrong) Text("Not quite. Think: what keeps you and them safe first?", style = PicoTheme.typography.titleMedium, color = AppColors.danger)
        } else {
            Feedback(true, ex.explain)
            Button(onClick = onFinish, size = ButtonDefaults.Regular) { Text("Continue") }
        }
    }
}

@Composable
private fun MythFactView(ex: MythFactExercise, onFinish: () -> Unit, modifier: Modifier) {
    var i by remember(ex) { mutableIntStateOf(0) }
    var answer by remember(ex) { mutableStateOf<Boolean?>(null) }
    val item = ex.items[i]
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Statement ${i + 1} of ${ex.items.size}", style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary)
        Text("\"${item.statement}\"", style = PicoTheme.typography.headlineSmall)
        val a = answer
        if (a == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { answer = false }, size = ButtonDefaults.Max) { Text("Myth") }
                Button(onClick = { answer = true }, size = ButtonDefaults.Max) { Text("Fact") }
            }
        } else {
            Feedback(a == item.fact, (if (item.fact) "It's a fact. " else "It's a myth. ") + item.explain)
            Button(onClick = {
                if (i + 1 < ex.items.size) { i += 1; answer = null } else onFinish()
            }, size = ButtonDefaults.Regular) { Text(if (i + 1 < ex.items.size) "Next statement" else "Continue") }
        }
    }
}

@Composable
private fun QuizView(ex: QuizExercise, onFinish: () -> Unit, modifier: Modifier) {
    var i by remember(ex) { mutableIntStateOf(0) }
    var picked by remember(ex) { mutableStateOf<Int?>(null) }
    val q = ex.questions[i]
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Question ${i + 1} of ${ex.questions.size}", style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary)
        Text(q.q, style = PicoTheme.typography.headlineSmall)
        val p = picked
        if (p == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                q.options.forEachIndexed { n, o -> Button(onClick = { picked = n }, size = ButtonDefaults.Regular) { Text(o) } }
            }
        } else {
            Text("Your answer: ${q.options[p]}", style = PicoTheme.typography.titleMedium)
            Feedback(p == q.correct, q.explain)
            Button(onClick = {
                if (i + 1 < ex.questions.size) { i += 1; picked = null } else onFinish()
            }, size = ButtonDefaults.Regular) { Text(if (i + 1 < ex.questions.size) "Next question" else "Continue") }
        }
    }
}

/** Two columns: text and buttons on the left, the 3D mannequin popping out on the right. */
@Composable
private fun WithMannequin(modifier: Modifier, onSpot: ((String) -> Unit)? = null, left: @Composable () -> Unit) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) { left() }
        MannequinView(Modifier.weight(1.1f).fillMaxHeight(), onSpot = onSpot)
    }
}

@Composable
private fun TapView(ex: TapExercise, onFinish: () -> Unit, modifier: Modifier) {
    var picked by remember(ex) { mutableStateOf<String?>(null) }
    val solved = picked == ex.correctSpot
    WithMannequin(modifier, onSpot = { if (!solved) picked = it }) {
        Text(ex.prompt, style = PicoTheme.typography.headlineSmall)
        Text("Tap a white spot on the mannequin, or pick it here.", style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ex.spotLabels.forEach { (id, label) ->
                Button(onClick = { if (!solved) picked = id }, size = ButtonDefaults.Regular) { Text(label) }
            }
        }
        picked?.let { p ->
            if (p == ex.correctSpot) {
                Feedback(true, ex.explain)
                Button(onClick = onFinish, size = ButtonDefaults.Regular) { Text("Continue") }
            } else {
                Feedback(false, "${ex.spotLabels[p]} is not the spot. Try again.")
            }
        }
    }
}

@Composable
private fun RhythmView(ex: RhythmExercise, onFinish: () -> Unit, modifier: Modifier) {
    val s = TrainerSession
    var startedAt by remember(ex) { mutableLongStateOf(0L) }
    var left by remember(ex) { mutableIntStateOf(ex.seconds) }
    LaunchedEffect(ex) { s.reset() }
    // The 30 s start with the first push.
    LaunchedEffect(s.pushes > 0) {
        if (s.pushes == 0) return@LaunchedEffect
        startedAt = SystemClock.elapsedRealtime()
        while (left > 0) {
            delay(250)
            left = (ex.seconds - (SystemClock.elapsedRealtime() - startedAt) / 1000).toInt().coerceAtLeast(0)
        }
        if (s.beatOn) s.toggleBeat()
    }
    val over = left == 0
    val score = Learn.rhythmScore(s.rhythmHits, s.rhythmTotal)
    WithMannequin(modifier) {
        Text("Keep 100–120 pushes a minute for ${ex.seconds} seconds. Goal: ${ex.goal}% in rhythm.", style = PicoTheme.typography.headlineSmall)
        Text(
            if (s.pushes == 0) "Tap the chest or Push to start." else if (over) "Time!" else "$left s left  ·  ${s.pushes} pushes",
            style = PicoTheme.typography.titleLarge,
        )
        Text("$score% in rhythm", style = PicoTheme.typography.headlineSmall, color = if (score >= ex.goal) AppColors.primary else AppColors.danger)
        if (!over) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { s.push() }, size = ButtonDefaults.Max) { Text("Push") }
                Button(
                    onClick = s::toggleBeat,
                    size = ButtonDefaults.Regular,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.danger, contentColor = AppColors.onStrong),
                ) { Text(if (s.beatOn) "Beat off" else "Help me: beat on") }
            }
        } else {
            Text(
                if (score >= ex.goal) "Challenge passed!" else "Not yet. Try to follow the beat.",
                style = PicoTheme.typography.titleMedium,
                color = if (score >= ex.goal) AppColors.primary else Color.Unspecified,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onFinish, size = ButtonDefaults.Regular) {
                    Text(if (score >= ex.goal) "Challenge passed! Continue" else "Save & continue (try again later)")
                }
                Button(onClick = { s.reset(); left = ex.seconds }, size = ButtonDefaults.Regular) { Text("Try again") }
            }
        }
    }
}
