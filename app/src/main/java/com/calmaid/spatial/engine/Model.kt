package com.calmaid.spatial.engine

/** Emergency categories, same keys and labels as CalmAid (src/components/Home.tsx QUICK). */
enum class Category(val key: String, val label: String, val urgent: Boolean = false) {
    UNCONSCIOUS("unconscious", "Unconscious", urgent = true),
    BLEEDING("bleeding", "Heavy bleeding", urgent = true),
    CHOKING("choking", "Choking", urgent = true),
    CIRCULATION("circulation", "Chest pain / fainting"),
    STROKE("stroke", "Stroke signs"),
    BURN("burn", "Burn"),
    SEIZURE("seizure", "Seizure"),
    ALLERGY("allergy", "Allergic reaction"),
    POISONING("poisoning", "Poisoning"),
    UNKNOWN("unknown", "Something else");

    companion object {
        /** The nine quick buttons on the home screen, in the original order. */
        val QUICK = entries.filter { it != UNKNOWN }
    }
}

enum class Age(val key: String, val label: String) {
    ADULT("adult", "Adult"),
    CHILD("child", "Child"),
    BABY("baby", "Baby"),
}

/** One screen in the guide: exactly one thing to do or answer (CalmAid src/types.ts GuideStep). */
data class GuideStep(
    val kind: Kind,
    val text: String,
    val detail: String? = null,
    /** Shows the call reminder and logs that emergency services were advised. */
    val call: Boolean = false,
    /** Optional countdown, e.g. cooling a burn for 20 minutes. */
    val timerSec: Int? = null,
) {
    enum class Kind { QUESTION, STEP, CPR, DONE }
}

/** A node of the offline decision tree (CalmAid src/engine/protocols.ts ProtoNode). */
sealed interface ProtoNode {
    data class Question(
        val text: String,
        val detail: String?,
        val yes: String,
        val no: String,
        val logYes: String,
        val logNo: String,
    ) : ProtoNode

    data class Step(
        val text: String,
        val detail: String?,
        val call: Boolean,
        val timerSec: Int?,
        val next: String,
    ) : ProtoNode

    data object Cpr : ProtoNode

    data class Done(val text: String, val detail: String?) : ProtoNode
}
