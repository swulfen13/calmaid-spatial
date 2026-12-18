package com.calmaid.spatial.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.calmaid.spatial.audio.Speech
import com.calmaid.spatial.engine.Age
import com.calmaid.spatial.engine.Category
import com.calmaid.spatial.engine.GuideEngine
import com.calmaid.spatial.engine.GuideStep
import com.calmaid.spatial.engine.Protocols
import com.calmaid.spatial.learn.LearnScreen
import com.calmaid.spatial.trainer.TrainerPanel
import com.calmaid.spatial.trainer.TrainerSession

/** Root of the emergency panel: banner on top, current screen, disclaimer at the bottom. */
@Composable
fun CalmAidApp(
    onOpenTrainer: (() -> Unit)? = null,
    onCloseTrainer: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val engine = remember {
        val json = context.assets.open("protocols.json").bufferedReader().use { it.readText() }
        GuideEngine(Protocols.parse(json))
    }
    val speech = remember { Speech(context) }
    DisposableEffect(Unit) { onDispose { speech.shutdown() } }

    var age by remember { mutableStateOf(Age.ADULT) }
    var step by remember { mutableStateOf<GuideStep?>(null) }
    var title by remember { mutableStateOf("") }
    var questions by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var learning by remember { mutableStateOf(false) }
    var learnDone by remember { mutableStateOf(setOf<String>()) }

    fun show(next: GuideStep?) {
        step = next
        canGoBack = engine.canGoBack
        if (next == null) speech.stop()
    }

    // Read every new step aloud, like the original (hands stay free).
    LaunchedEffect(step) {
        step?.let { speech.speak(listOfNotNull(it.text, it.detail).joinToString(" ")) }
    }

    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EmergencyBanner(onStartCpr = {
            learning = false
            onCloseTrainer()
            title = "Not breathing: CPR"
            questions = 0
            show(engine.startCpr(age))
        })

        val current = step
        if (learning) {
            LearnScreen(
                done = learnDone,
                onDone = { learnDone = learnDone + it },
                onHome = { learning = false },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        } else if (TrainerSession.open) {
            // The 3D mannequin stands in its own volume; its controls live here, next to it.
            TrainerPanel(onClose = onCloseTrainer, modifier = Modifier.weight(1f).fillMaxWidth())
        } else if (current == null) {
            HomeScreen(
                age = age,
                onAgeChange = { age = it },
                onStart = { cat: Category ->
                    title = "${cat.label} · ${age.label}"
                    val first = engine.start(cat, age)
                    questions = if (first.kind == GuideStep.Kind.QUESTION) 1 else 0
                    show(first)
                },
                onOpenTrainer = onOpenTrainer,
                onOpenLearn = { learning = true },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        } else {
            GuideScreen(
                title = title,
                step = current,
                questionNumber = questions,
                canGoBack = canGoBack,
                onAnswer = { yes ->
                    val next = engine.answer(yes)
                    if (next.kind == GuideStep.Kind.QUESTION) questions += 1
                    show(next)
                },
                onNext = { show(engine.next()) },
                onBack = {
                    val prev = engine.back()
                    if (current.kind == GuideStep.Kind.QUESTION && questions > 1) questions -= 1
                    show(prev)
                },
                onHome = { show(null) },
                onSpeak = { speech.speak(it) },
                onOpenTrainer = onOpenTrainer,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }

        Disclaimer(Modifier.fillMaxWidth())
    }
}
