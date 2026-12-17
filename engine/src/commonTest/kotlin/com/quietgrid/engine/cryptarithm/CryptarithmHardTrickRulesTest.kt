package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals

class CryptarithmHardTrickRulesTest {
    @Test
    fun `same digit numbers need a multiple of 37`() {
        val state = stateOf(listOf("CD * F = HHH"))
        appliedStep(CryptarithmTechnique.SAME_DIGIT_NUMBERS, state)
        assertEquals(setOf(3, 7), state.candidates('C'))
        assertEquals(setOf(4, 7), state.candidates('D'))
    }

    @Test
    fun `divisible by five ends in zero or five`() {
        val state = stateOf(listOf("CD / F = H"), givens = mapOf('F' to 5))
        appliedStep(CryptarithmTechnique.DIVISIBILITY, state)
        assertEquals(setOf(0), state.candidates('D'))
    }

    @Test
    fun `casting out nines leaves zero or nine`() {
        val state = stateOf(listOf("CD + F = DH"), givens = mapOf('C' to 2, 'F' to 7))
        appliedStep(CryptarithmTechnique.CASTING_OUT_NINES, state)
        assertEquals(setOf(0, 9), state.candidates('H'))
    }

    @Test
    fun `carry chain opens send more money`() {
        val state = stateOf(listOf("CDFH + KLMD = KLFDN"), givens = mapOf('K' to 1))
        appliedStep(CryptarithmTechnique.CARRY_CHAIN, state)
        assertEquals(setOf(0), state.candidates('L'))
        assertEquals(setOf(8, 9), state.candidates('C'))
    }

    @Test
    fun `power digits of a cube ending in itself`() {
        val state = stateOf(listOf("C ^ D = FHC"), givens = mapOf('D' to 3))
        appliedStep(CryptarithmTechnique.POWER_DIGITS, state)
        assertEquals(setOf(0, 1, 4, 5, 6, 9), state.candidates('C'))
    }
}
