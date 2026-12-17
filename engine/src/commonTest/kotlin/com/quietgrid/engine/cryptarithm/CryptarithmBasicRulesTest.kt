package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CryptarithmBasicRulesTest {
    private val sevenOnlyInN = "CDFHJKLMP".associate { it to (0..9).toSet() - 7 }

    private fun fixedBy(technique: CryptarithmTechnique, state: CryptarithmSolverState): Map<Char, Int> =
        assertNotNull(findCryptarithmStep(technique, state)).fixed

    @Test
    fun `work it out fixes the last letter`() {
        val state = stateOf(listOf("C + D = F"), givens = mapOf('C' to 2, 'D' to 5))
        assertEquals(mapOf('F' to 7), fixedBy(CryptarithmTechnique.WORK_IT_OUT, state))
    }

    @Test
    fun `column work out fixes a units letter`() {
        val state = stateOf(listOf("CD + FH = KL"), givens = mapOf('D' to 3, 'H' to 4))
        assertEquals(mapOf('L' to 7), fixedBy(CryptarithmTechnique.COLUMN_WORK_OUT, state))
    }

    @Test
    fun `leading one fixes the carry letter`() {
        val state = stateOf(listOf("C + D = FH"))
        assertEquals(mapOf('F' to 1), fixedBy(CryptarithmTechnique.LEADING_ONE, state))
    }

    @Test
    fun `only digit left fixes the letter`() {
        val state = stateOf(listOf("C + D = F"), candidates = mapOf('F' to setOf(8)))
        assertEquals(mapOf('F' to 8), fixedBy(CryptarithmTechnique.ONLY_DIGIT_LEFT, state))
    }

    @Test
    fun `only letter left fixes the one letter that can hold a digit`() {
        val state = stateOf(listOf("CD + FH = JK", "L + M = NP"), candidates = sevenOnlyInN)
        assertEquals(mapOf('N' to 7), fixedBy(CryptarithmTechnique.ONLY_LETTER_LEFT, state))
    }

    @Test
    fun `only letter left needs ten letters`() {
        val state = stateOf(listOf("CD + FH = JK", "L + M = NC"), candidates = sevenOnlyInN)
        assertNull(findCryptarithmStep(CryptarithmTechnique.ONLY_LETTER_LEFT, state))
    }
}
