package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CryptarithmTrickRulesTest {
    @Test
    fun `reversal gives the digit sum`() {
        val state = stateOf(listOf("CD + DC = FF"), givens = mapOf('F' to 7))
        val step = appliedStep(CryptarithmTechnique.REVERSAL, state)
        assertEquals("C + D = F", step.derivedText)
        assertEquals((1..6).toSet(), state.candidates('C'))
    }

    @Test
    fun `zero and one fixes the multiplier`() {
        val state = stateOf(listOf("CD * F = CD"))
        appliedStep(CryptarithmTechnique.ZERO_AND_ONE, state)
        assertEquals(setOf(1), state.candidates('F'))
    }

    @Test
    fun `squares list the two-digit squares`() {
        val state = stateOf(listOf("C * C = DF"))
        appliedStep(CryptarithmTechnique.SQUARES, state)
        assertEquals(setOf(4, 7, 8, 9), state.candidates('C'))
        assertEquals(setOf(1, 4, 6, 8), state.candidates('D'))
        assertEquals(setOf(1, 4, 6, 9), state.candidates('F'))
    }

    @Test
    fun `units digit of a square ending in itself`() {
        val state = stateOf(listOf("CD * D = FHD"))
        appliedStep(CryptarithmTechnique.UNITS_DIGIT, state)
        assertEquals(setOf(0, 1, 5, 6), state.candidates('D'))
    }

    @Test
    fun `odd and even makes a double even`() {
        val state = stateOf(listOf("C + C = DF"))
        appliedStep(CryptarithmTechnique.ODD_AND_EVEN, state)
        assertEquals(setOf(0, 2, 4, 6, 8), state.candidates('F'))
    }

    @Test
    fun `a trick on a narrowed letter is chained`() {
        val result = solveCryptarithm(puzzleOf(listOf("CD + DC = FF", "F * F = HK"), mapOf('C' to 2)))
        val reversal = result.steps.indexOfFirst { it.technique == CryptarithmTechnique.REVERSAL }
        val squares = assertNotNull(result.steps.firstOrNull { it.technique == CryptarithmTechnique.SQUARES })
        assertEquals(reversal, squares.chainedFrom)
    }
}
