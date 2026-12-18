package com.calmaid.spatial

import com.calmaid.spatial.engine.Age
import com.calmaid.spatial.engine.Category
import com.calmaid.spatial.engine.GuideEngine
import com.calmaid.spatial.engine.GuideStep
import com.calmaid.spatial.engine.ProtoNode
import com.calmaid.spatial.engine.Protocols
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Same safety checks as the original app's protocol tests: every path for adult / child / baby
 * has valid links, asks at most 2 questions before the first action, and ends safely.
 */
class ProtocolsTest {
    private val protocols = Protocols.parse(File("src/main/assets/protocols.json").readText())

    private fun links(node: ProtoNode): List<String> = when (node) {
        is ProtoNode.Question -> listOf(node.yes, node.no)
        is ProtoNode.Step -> listOf(node.next)
        else -> emptyList()
    }

    @Test
    fun allLinksResolveForEveryAge() {
        for (age in Age.entries) for (id in protocols.nodeIds) {
            val node = protocols.node(id, age)!!
            for (target in links(node)) assertNotNull("$age $id -> $target", protocols.node(target, age))
        }
    }

    @Test
    fun atMostTwoQuestionsBeforeFirstAction() {
        for (age in Age.entries) for (cat in Category.entries) {
            fun walk(id: String, asked: Int) {
                when (val node = protocols.node(id, age)!!) {
                    is ProtoNode.Question -> {
                        assertTrue("$age $cat asks a 3rd question at $id", asked < 2)
                        walk(node.yes, asked + 1)
                        walk(node.no, asked + 1)
                    }
                    else -> Unit // first action reached
                }
            }
            walk(protocols.startNodeFor(cat), 0)
        }
    }

    @Test
    fun everyPathEndsInDoneOrCpr() {
        for (age in Age.entries) for (cat in Category.entries) {
            val seen = mutableSetOf<String>()
            fun walk(id: String) {
                if (!seen.add(id)) return // loops (e.g. choking: repeat back blows) are allowed
                val node = protocols.node(id, age)!!
                val next = links(node)
                if (next.isEmpty()) assertTrue("$age $cat ends at $id", node is ProtoNode.Done || node is ProtoNode.Cpr)
                next.forEach(::walk)
            }
            walk(protocols.startNodeFor(cat))
        }
    }

    @Test
    fun notBreathingLeadsToCpr() {
        val engine = GuideEngine(protocols)
        engine.start(Category.UNCONSCIOUS, Age.ADULT)
        engine.answer(false) // does not react
        val call = engine.answer(false) // not breathing
        assertTrue(call.call)
        engine.next() // AED
        assertEquals(GuideStep.Kind.CPR, engine.next().kind)
    }

    @Test
    fun babyChokingNeverUsesBellyThrusts() {
        val engine = GuideEngine(protocols)
        engine.start(Category.CHOKING, Age.BABY)
        engine.answer(false) // cannot cough, cry or breathe
        val texts = (1..3).map { engine.next().text.lowercase() }
        assertTrue(texts.none { "belly thrust" in it })
        assertTrue(texts.any { "two fingers" in it })
    }
}
