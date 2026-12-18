package com.calmaid.spatial.engine

/**
 * Deterministic offline decision tree, a direct port of CalmAid's LocalEngine
 * (src/engine/localEngine.ts). Max. 2 yes/no questions, then one action per screen.
 * Never fails, never waits, no network.
 */
class GuideEngine(private val protocols: Protocols) {
    var age: Age = Age.ADULT
        private set
    var category: Category = Category.UNKNOWN
        private set
    private var current = protocols.startNodeFor(Category.UNKNOWN)

    /** Handover-log line for the last answered question. */
    var lastAnswerLog: String = ""
        private set

    /** Ids of the nodes visited, oldest first (used for "back"). */
    private val history = ArrayDeque<String>()

    fun start(category: Category, age: Age): GuideStep {
        this.category = category
        this.age = age
        history.clear()
        current = protocols.startNodeFor(category)
        return step()
    }

    /** Jump straight into CPR ("Not breathing? Start CPR"), like the original's always-visible shortcut. */
    fun startCpr(age: Age): GuideStep {
        this.age = age
        this.category = Category.UNCONSCIOUS
        history.clear()
        current = CPR_ENTRY
        return step()
    }

    fun answer(yes: Boolean): GuideStep {
        val node = protocols.node(current, age)
        if (node is ProtoNode.Question) {
            lastAnswerLog = if (yes) node.logYes else node.logNo
            history.addLast(current)
            current = if (yes) node.yes else node.no
        }
        return step()
    }

    fun next(): GuideStep {
        val node = protocols.node(current, age)
        if (node is ProtoNode.Step) {
            history.addLast(current)
            current = node.next
        }
        return step()
    }

    val canGoBack: Boolean get() = history.isNotEmpty()

    fun back(): GuideStep {
        history.removeLastOrNull()?.let { current = it }
        return step()
    }

    fun step(): GuideStep {
        val node = protocols.node(current, age) ?: protocols.node(FALLBACK_DONE, age)!!
        return toStep(node)
    }

    private fun toStep(node: ProtoNode): GuideStep = when (node) {
        is ProtoNode.Question -> GuideStep(GuideStep.Kind.QUESTION, node.text, node.detail)
        is ProtoNode.Step -> GuideStep(GuideStep.Kind.STEP, node.text, node.detail, node.call, node.timerSec)
        is ProtoNode.Cpr -> CPR_STEP.getValue(age)
        is ProtoNode.Done -> GuideStep(GuideStep.Kind.DONE, node.text, node.detail)
    }

    companion object {
        const val CPR_ENTRY = "cpr_call"
        private const val FALLBACK_DONE = "unk_done"

        /** CPR coaching text per age, from CalmAid src/engine/localEngine.ts CPR_STEP. */
        val CPR_STEP: Map<Age, GuideStep> = mapOf(
            Age.ADULT to GuideStep(
                GuideStep.Kind.CPR,
                "Push hard and fast in the center of the chest.",
                "Two hands, arms straight, 5–6 cm deep. Follow the beat. Do not stop.",
            ),
            Age.CHILD to GuideStep(
                GuideStep.Kind.CPR,
                "Push hard and fast in the center of the chest.",
                "One or two hands, about 5 cm deep (a third of the chest). Follow the beat.",
            ),
            Age.BABY to GuideStep(
                GuideStep.Kind.CPR,
                "Push with two fingers in the center of the chest.",
                "About 4 cm deep, baby on a firm surface. Follow the beat. Do not stop.",
            ),
        )
    }
}
