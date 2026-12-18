package com.calmaid.spatial.engine

import org.json.JSONObject

/**
 * CalmAid's reviewed offline first-aid protocols, loaded from assets/protocols.json.
 * That file is exported unchanged from the original app (tools/export-protocols.mjs),
 * so the PICO port shows exactly the same, reviewed guidance.
 */
class Protocols(
    private val startNode: Map<String, String>,
    private val nodes: Map<String, ProtoNode>,
    private val ageOverrides: Map<String, Map<String, ProtoNode>>,
) {
    fun startNodeFor(category: Category): String =
        startNode[category.key] ?: startNode.getValue(Category.UNKNOWN.key)

    /** Age-specific node first (child / baby), then the adult default. */
    fun node(id: String, age: Age): ProtoNode? =
        (if (age != Age.ADULT) ageOverrides[age.key]?.get(id) else null) ?: nodes[id]

    val nodeIds: Set<String> get() = nodes.keys

    companion object {
        fun parse(json: String): Protocols {
            val root = JSONObject(json)
            return Protocols(
                startNode = root.getJSONObject("startNode").toStringMap(),
                nodes = root.getJSONObject("nodes").toNodeMap(),
                ageOverrides = root.getJSONObject("ageOverrides").let { o ->
                    o.keys().asSequence().associateWith { o.getJSONObject(it).toNodeMap() }
                },
            )
        }

        private fun JSONObject.toStringMap(): Map<String, String> =
            keys().asSequence().associateWith { getString(it) }

        private fun JSONObject.toNodeMap(): Map<String, ProtoNode> =
            keys().asSequence().associateWith { parseNode(getJSONObject(it)) }

        private fun JSONObject.optText(key: String): String? =
            if (has(key) && !isNull(key)) getString(key) else null

        private fun parseNode(o: JSONObject): ProtoNode = when (val kind = o.getString("kind")) {
            "question" -> ProtoNode.Question(
                text = o.getString("text"),
                detail = o.optText("detail"),
                yes = o.getString("yes"),
                no = o.getString("no"),
                logYes = o.getString("logYes"),
                logNo = o.getString("logNo"),
            )
            "step" -> ProtoNode.Step(
                text = o.getString("text"),
                detail = o.optText("detail"),
                call = o.optBoolean("call", false),
                timerSec = if (o.has("timerSec")) o.getInt("timerSec") else null,
                next = o.getString("next"),
            )
            "cpr" -> ProtoNode.Cpr
            "done" -> ProtoNode.Done(o.getString("text"), o.optText("detail"))
            else -> error("Unknown protocol node kind: $kind")
        }
    }
}
