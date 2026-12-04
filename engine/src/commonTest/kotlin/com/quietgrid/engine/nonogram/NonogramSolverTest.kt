package com.quietgrid.engine.nonogram

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class NonogramSolverTest {
    private val u = UNKNOWN

    @Test
    fun `solveNonogramLine forces the cells a lone block covers in every position`() {
        val solution = assertNotNull(solveNonogramLine(intArrayOf(u, u, u, u), intArrayOf(3)))
        assertEquals(listOf(true, false, false, true), solution.canEmpty.toList())
    }

    @Test
    fun `solveNonogramLine puts every block as far left and as far right as it can go`() {
        val solution = assertNotNull(solveNonogramLine(IntArray(10) { u }, intArrayOf(2, 3)))
        assertEquals(listOf(0, 3), solution.leftmost.toList())
        assertEquals(listOf(4, 7), solution.rightmost.toList())
    }

    @Test
    fun `solveNonogramLine returns null when no placement fits the known cells`() {
        assertNull(solveNonogramLine(intArrayOf(FILLED, EMPTY, FILLED, u), intArrayOf(1)))
    }

    @Test
    fun `isNonogramLineComplete matches run-lengths exactly`() {
        assertEquals(true, isNonogramLineComplete(listOf(1, 1, 0, 1), listOf(2, 1)))
        assertEquals(false, isNonogramLineComplete(listOf(1, 1, 0, 1), listOf(1, 1)))
    }

    @Test
    fun `countNonogramSolutions finds exactly one answer when the clues pin the picture down`() {
        val rowClues = listOf(listOf(5), listOf(1, 1), listOf(5))
        val colClues = listOf(listOf(3), listOf(1, 1), listOf(1, 1), listOf(1, 1), listOf(3))
        assertEquals(1, countNonogramSolutions(rowClues, colClues))
    }

    @Test
    fun `countNonogramSolutions stops at two for a diagonal that can be drawn either way`() {
        val ones = listOf(listOf(1), listOf(1))
        assertEquals(2, countNonogramSolutions(ones, ones))
    }
}
