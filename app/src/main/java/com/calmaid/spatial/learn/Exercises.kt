package com.calmaid.spatial.learn

/**
 * Learn mode light: five exercises taken unchanged from CalmAid src/learn
 * (path.ts unit 1 + the CPR lesson quiz in lessons.ts). Content follows public lay
 * first-aid guidance (ERC Guidelines 2021, AHA, Red Cross) and does not replace a course.
 */
sealed class Exercise(val id: String, val title: String, val kicker: String)

class OrderExercise(val prompt: String, val steps: List<String>, val explain: String) :
    Exercise("order", "The chain of survival", "Put in order")

class MythFactItem(val statement: String, val fact: Boolean, val explain: String)
class MythFactExercise(val items: List<MythFactItem>) : Exercise("myth", "Myth or fact? CPR", "Myth or fact")

class QuizQuestion(val q: String, val options: List<String>, val correct: Int, val explain: String)
class QuizExercise(val questions: List<QuizQuestion>) : Exercise("quiz", "CPR: push hard, push fast", "Quick quiz")

/** "Tap the right spot" on the 3D mannequin. Spot ids match [com.calmaid.spatial.trainer.MannequinScene.spots]. */
class TapExercise(val prompt: String, val correctSpot: String, val spotLabels: Map<String, String>, val explain: String) :
    Exercise("tap", "Where do your hands go?", "Tap the right spot")

class RhythmExercise(val goal: Int, val seconds: Int) : Exercise("rhythm", "Rhythm challenge", "Rhythm challenge")

object Learn {
    val EXERCISES: List<Exercise> = listOf(
        OrderExercise(
            prompt = "Someone collapses in front of you. Put the steps in the right order.",
            steps = listOf(
                "Make sure it is safe",
                "Tap and shout: are you okay?",
                "Check breathing (10 s)",
                "Call 112 / 911, speaker on",
                "Start pushing on the chest",
            ),
            explain = "Safety first, then check, then call, then CPR. Calling early brings the defibrillator and the ambulance.",
        ),
        MythFactExercise(
            listOf(
                MythFactItem("You can hurt someone by doing CPR when they really need it.", false,
                    "Without CPR they will die. Broken ribs can heal: pushing is always better than doing nothing."),
                MythFactItem("Gasping every few seconds counts as normal breathing.", false,
                    "Rare gasps are common in cardiac arrest. Treat them as not breathing."),
                MythFactItem("Anyone can use a defibrillator (AED).", true,
                    "AEDs talk you through every step and only shock when needed."),
                MythFactItem("You should push about 5–6 cm deep on an adult.", true,
                    "About a third of the chest depth, 100–120 times a minute."),
            ),
        ),
        QuizExercise(
            listOf(
                QuizQuestion("How fast should you push?", listOf("60 per minute", "100–120 per minute", "As fast as possible"), 1,
                    "100–120 pushes per minute keeps blood moving. Too fast means too shallow."),
                QuizQuestion("How deep for an adult?", listOf("1–2 cm", "5–6 cm", "10 cm"), 1,
                    "About 5–6 cm, roughly a third of the chest depth."),
                QuizQuestion("When do you stop?", listOf("After 2 minutes", "When help or an AED takes over", "When you feel unsure"), 1,
                    "Only stop when professionals or the AED tell you to, or the person clearly wakes up."),
            ),
        ),
        TapExercise(
            prompt = "Tap where you place your hands for CPR.",
            correctSpot = "chest",
            spotLabels = linkedMapOf(
                "upper_chest" to "Upper chest",
                "chest" to "Middle of the chest",
                "left_ribs" to "Side of the ribs",
                "belly" to "Belly",
            ),
            explain = "Middle of the chest, on the lower half of the breastbone, between the nipples.",
        ),
        RhythmExercise(goal = 60, seconds = 30),
    )

    /** Order exercise: is [pick] the next correct step after [placed] steps? */
    fun isNextStep(ex: OrderExercise, placed: Int, pick: String): Boolean = ex.steps.getOrNull(placed) == pick

    /** A push interval (ms) is in rhythm when it means 100–120 pushes a minute. */
    fun inRhythm(intervalMs: Long): Boolean = intervalMs > 0 && (60_000 / intervalMs) in 100..120

    /** Share of intervals in rhythm, 0–100. */
    fun rhythmScore(hits: Int, total: Int): Int = if (total == 0) 0 else hits * 100 / total
}
