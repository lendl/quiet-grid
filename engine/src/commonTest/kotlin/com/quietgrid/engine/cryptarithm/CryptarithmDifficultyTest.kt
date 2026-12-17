package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun step(technique: CryptarithmTechnique, chainedFrom: Int? = null) = CryptarithmStep(technique, chainedFrom = chainedFrom)

private fun workOuts(count: Int) = List(count) { step(CryptarithmTechnique.WORK_IT_OUT) }

private fun freeChoices(count: Int) = List(count) { step(CryptarithmTechnique.FREE_CHOICE) }

private fun solved(steps: List<CryptarithmStep>) = CryptarithmSolveResult(
    solved = true,
    steps = steps,
    freeChoices = steps.count { it.technique == CryptarithmTechnique.FREE_CHOICE },
    freeChoiceHolds = true,
)

private fun profileOf(steps: List<CryptarithmStep>) = analyzeCryptarithmSolveResult(solved(steps))

class CryptarithmDifficultyTest {
    @Test
    fun `three work outs grade easy`() {
        assertEquals("easy", classifyCryptarithmGrade(solved(workOuts(3))))
    }

    @Test
    fun `a reversal grades medium`() {
        assertEquals("medium", classifyCryptarithmGrade(solved(listOf(step(CryptarithmTechnique.REVERSAL)) + workOuts(3))))
    }

    @Test
    fun `a depth three what-if grades hard`() {
        val whatIf = CryptarithmStep(CryptarithmTechnique.WHAT_IF, whatIfDepth = 3)
        assertEquals("hard", classifyCryptarithmGrade(solved(listOf(whatIf) + workOuts(3))))
    }

    @Test
    fun `a carry chain grades expert`() {
        assertEquals("expert", classifyCryptarithmGrade(solved(listOf(step(CryptarithmTechnique.CARRY_CHAIN)) + workOuts(3))))
    }

    @Test
    fun `an unsolved result has no grade`() {
        assertNull(classifyCryptarithmGrade(CryptarithmSolveResult(false, workOuts(2), 0, true)))
    }

    @Test
    fun `easy with a trick fails the shape`() {
        assertFalse(meetsCryptarithmShape("easy", profileOf(workOuts(3) + step(CryptarithmTechnique.REVERSAL)), carries = 0))
    }

    @Test
    fun `medium with two tricks fails the shape`() {
        val steps = listOf(step(CryptarithmTechnique.REVERSAL), step(CryptarithmTechnique.SQUARES)) + workOuts(3)
        assertFalse(meetsCryptarithmShape("medium", profileOf(steps), carries = 0))
    }

    @Test
    fun `expert with two unchained tricks fails the shape`() {
        val steps = listOf(step(CryptarithmTechnique.CARRY_CHAIN), step(CryptarithmTechnique.REVERSAL)) + workOuts(7)
        assertFalse(meetsCryptarithmShape("expert", profileOf(steps), carries = 0))
    }

    @Test
    fun `expert with a chained trick passes the shape`() {
        val steps = listOf(step(CryptarithmTechnique.CARRY_CHAIN), step(CryptarithmTechnique.REVERSAL, chainedFrom = 0)) + workOuts(7)
        assertTrue(meetsCryptarithmShape("expert", profileOf(steps), carries = 0))
    }

    @Test
    fun `free choices are not real steps`() {
        assertFalse(meetsCryptarithmShape("easy", profileOf(workOuts(2) + freeChoices(1)), carries = 0))
    }

    @Test
    fun `three free choices fail the shape`() {
        assertFalse(meetsCryptarithmShape("easy", profileOf(workOuts(3) + freeChoices(3)), carries = 0))
    }
}
