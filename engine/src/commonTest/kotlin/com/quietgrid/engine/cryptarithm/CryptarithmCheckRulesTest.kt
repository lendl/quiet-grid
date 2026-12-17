package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CryptarithmCheckRulesTest {
    @Test
    fun `case check lists two pairs`() {
        val state = stateOf(listOf("C * D = F"), givens = mapOf('F' to 6))
        appliedStep(CryptarithmTechnique.CASE_CHECK, state)
        assertEquals(setOf(2, 3), state.candidates('C'))
        assertEquals(setOf(2, 3), state.candidates('D'))
    }

    @Test
    fun `six pairs are within the cap`() {
        val state = stateOf(listOf("C + D = F"), givens = mapOf('F' to 8))
        assertNotNull(findCryptarithmStep(CryptarithmTechnique.CASE_CHECK, state))
    }

    @Test
    fun `seven pairs are above the cap`() {
        val state = stateOf(listOf("C - D = F"), givens = mapOf('F' to 1))
        assertNull(findCryptarithmStep(CryptarithmTechnique.CASE_CHECK, state))
    }

    @Test
    fun `carry cases keep two digits`() {
        val state = stateOf(listOf("CD + FH = KL"), givens = mapOf('C' to 2, 'F' to 3))
        appliedStep(CryptarithmTechnique.CARRY_CASES, state)
        assertEquals(setOf(5, 6), state.candidates('K'))
    }

    @Test
    fun `size check bounds a product`() {
        val state = stateOf(listOf("CD * F = HK"), givens = mapOf('F' to 5))
        appliedStep(CryptarithmTechnique.SIZE_CHECK, state)
        assertEquals(setOf(1), state.candidates('C'))
    }

    @Test
    fun `letter pair clears the other letters`() {
        val state = stateOf(listOf("C + D = F"), candidates = mapOf('C' to setOf(2, 3), 'D' to setOf(2, 3), 'F' to setOf(2, 3, 4)))
        appliedStep(CryptarithmTechnique.LETTER_PAIR, state)
        assertEquals(setOf(4), state.candidates('F'))
    }
}
