package com.calmaid.spatial

import com.calmaid.spatial.engine.Age
import com.calmaid.spatial.engine.GuideEngine
import com.calmaid.spatial.engine.ProtoNode
import com.calmaid.spatial.engine.Protocols
import com.calmaid.spatial.ui.ENCOURAGE
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Every line the app reads aloud has a recorded clip (re-run tools/generate-voice.py if this fails). */
class VoiceIndexTest {
    private val assets = File("src/main/assets")
    private val index = JSONObject(File(assets, "voice/index.json").readText())
    private val protocols = Protocols.parse(File(assets, "protocols.json").readText())

    private fun utterance(text: String, detail: String?) = listOfNotNull(text, detail).joinToString(" ")

    @Test
    fun everySpokenLineHasAClip() {
        val lines = mutableSetOf<String>()
        for (age in Age.entries) for (id in protocols.nodeIds) {
            when (val n = protocols.node(id, age)) {
                is ProtoNode.Question -> lines += utterance(n.text, n.detail)
                is ProtoNode.Step -> lines += utterance(n.text, n.detail)
                is ProtoNode.Done -> lines += utterance(n.text, n.detail)
                else -> Unit
            }
        }
        GuideEngine.CPR_STEP.values.forEach { lines += utterance(it.text, it.detail) }
        lines += ENCOURAGE
        val missing = lines.filterNot { index.has(it) }
        assertTrue("Missing voice clips: $missing", missing.isEmpty())
        for (key in index.keys()) assertTrue(File(assets, "voice/" + index.getString(key)).isFile)
    }
}
