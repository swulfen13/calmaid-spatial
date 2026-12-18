package com.calmaid.spatial

import com.calmaid.spatial.learn.Learn
import com.calmaid.spatial.learn.OrderExercise
import com.calmaid.spatial.learn.TapExercise
import com.calmaid.spatial.trainer.MannequinScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearnTest {
    @Test fun fiveExercisesWithUniqueIds() {
        assertEquals(5, Learn.EXERCISES.size)
        assertEquals(5, Learn.EXERCISES.map { it.id }.toSet().size)
    }

    @Test fun orderAcceptsOnlyTheNextStep() {
        val ex = Learn.EXERCISES.filterIsInstance<OrderExercise>().single()
        assertTrue(Learn.isNextStep(ex, 0, "Make sure it is safe"))
        assertFalse(Learn.isNextStep(ex, 0, "Start pushing on the chest"))
        assertTrue(Learn.isNextStep(ex, 4, "Start pushing on the chest"))
    }

    @Test fun rhythmWindowIs100To120PerMinute() {
        assertTrue(Learn.inRhythm(545)) // 110 / min
        assertTrue(Learn.inRhythm(500)) // 120
        assertTrue(Learn.inRhythm(600)) // 100
        assertFalse(Learn.inRhythm(700)) // ~85
        assertFalse(Learn.inRhythm(400)) // 150
        assertEquals(75, Learn.rhythmScore(3, 4))
        assertEquals(0, Learn.rhythmScore(0, 0))
    }

    @Test fun tapSpotsExistOnTheMannequin() {
        val ex = Learn.EXERCISES.filterIsInstance<TapExercise>().single()
        assertTrue(ex.spotLabels.keys.all { it in MannequinScene.SPOT_IDS })
        assertTrue(ex.correctSpot in ex.spotLabels)
    }
}
