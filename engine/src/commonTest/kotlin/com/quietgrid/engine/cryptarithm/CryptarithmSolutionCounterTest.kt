package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals

class CryptarithmSolutionCounterTest {
    private fun puzzleOf(vararg lines: String) = CryptarithmPuzzle(lines.map(::parseCryptarithmEquation), emptyMap())

    private val sendMoreMoney = puzzleOf("CDFH + KLMD = KLFDN")
    private val looseSum = puzzleOf("C + D = F")

    @Test
    fun `send more money has one answer`() {
        assertEquals(1, countCryptarithmSolutions(sendMoreMoney))
    }

    @Test
    fun `send more money finds its answer`() {
        val expected = mapOf('C' to 9, 'D' to 5, 'F' to 6, 'H' to 7, 'K' to 1, 'L' to 0, 'M' to 8, 'N' to 2)
        assertEquals(expected, findCryptarithmSolution(sendMoreMoney))
    }

    @Test
    fun `a loose sum is counted up to the cap`() {
        assertEquals(2, countCryptarithmSolutions(looseSum, cap = 2))
    }

    @Test
    fun `fixed digits narrow the count`() {
        assertEquals(1, countCryptarithmSolutions(looseSum, fixed = mapOf('C' to 8, 'D' to 1)))
    }

    @Test
    fun `candidates limit the search`() {
        assertEquals(0, countCryptarithmSolutions(looseSum, candidates = mapOf('C' to setOf(2), 'D' to setOf(9))))
    }
}
