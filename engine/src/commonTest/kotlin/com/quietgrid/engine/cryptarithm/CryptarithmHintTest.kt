package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class CryptarithmHintTest {
    @Test
    fun `an impossible equation is pointed out`() {
        val puzzle = puzzleOf(listOf("C + D = F", "F + D = H"))
        val hint = findCryptarithmHint(puzzle, mapOf('C' to 5, 'D' to 6), recentFirst = listOf('D', 'C'), allowFreeChoice = false)
        assertEquals(CryptarithmHint.BrokenEquation(0), hint)
    }

    @Test
    fun `conflicting digits name the latest letter`() {
        val puzzle = puzzleOf(listOf("C + D = F", "C + H = K"))
        val digits = mapOf('D' to 4, 'F' to 5, 'H' to 2, 'K' to 9)
        val hint = findCryptarithmHint(puzzle, digits, recentFirst = listOf('K', 'H', 'F', 'D'), allowFreeChoice = false)
        assertEquals(CryptarithmHint.DeadEnd('K'), hint)
    }

    @Test
    fun `the next step comes from the player's digits`() {
        val hint = findCryptarithmHint(puzzleOf(listOf("CD + DC = FF")), mapOf('F' to 7), recentFirst = listOf('F'), allowFreeChoice = false)
        val step = assertIs<CryptarithmHint.Step>(hint).step
        assertEquals(CryptarithmTechnique.COLUMN_CHECK, step.technique)
        assertEquals(mapOf('C' to setOf(8, 9), 'D' to setOf(8, 9)), step.removed)
    }

    @Test
    fun `remembered eliminations move the hint on`() {
        val puzzle = puzzleOf(listOf("C + D = F"), mapOf('C' to 2))
        val known = mapOf('D' to setOf(0, 8, 9), 'F' to setOf(0, 1, 4))
        val hint = findCryptarithmHint(puzzle, mapOf('C' to 2), recentFirst = emptyList(), known = known, allowFreeChoice = true)
        assertEquals(CryptarithmHint.FreeChoice('D', 1), hint)
    }
}
