package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CryptarithmRulesTest {
    private val reversal = parseCryptarithmEquation("CD + DC = FF")

    private fun puzzleOf(vararg lines: String) = CryptarithmPuzzle(lines.map(::parseCryptarithmEquation), emptyMap())

    @Test
    fun `a filled true line is TRUE`() {
        assertEquals(CryptarithmLineStatus.TRUE, cryptarithmLineStatus(reversal, mapOf('C' to 3, 'D' to 4, 'F' to 7)))
    }

    @Test
    fun `a filled false line is FALSE`() {
        assertEquals(CryptarithmLineStatus.FALSE, cryptarithmLineStatus(reversal, mapOf('C' to 3, 'D' to 4, 'F' to 8)))
    }

    @Test
    fun `a line with a missing digit is OPEN`() {
        assertEquals(CryptarithmLineStatus.OPEN, cryptarithmLineStatus(reversal, mapOf('C' to 3, 'D' to 4)))
    }

    @Test
    fun `the medium example solution is solved`() {
        val puzzle = puzzleOf("CD + DC = FF", "F * C = KH")
        assertTrue(isCryptarithmSolved(puzzle, mapOf('C' to 3, 'D' to 4, 'F' to 7, 'H' to 1, 'K' to 2)))
    }

    @Test
    fun `a leading zero is not solved`() {
        assertFalse(isCryptarithmSolved(puzzleOf("D + C = FH"), mapOf('D' to 2, 'C' to 3, 'F' to 0, 'H' to 5)))
    }

    @Test
    fun `a repeated digit is not solved`() {
        assertFalse(isCryptarithmSolved(puzzleOf("C + C = D"), mapOf('C' to 0, 'D' to 0)))
    }
}
