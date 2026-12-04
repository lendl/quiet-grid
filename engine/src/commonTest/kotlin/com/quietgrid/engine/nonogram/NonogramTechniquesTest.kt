package com.quietgrid.engine.nonogram

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class NonogramTechniquesTest {
    private val u = UNKNOWN

    private fun values(technique: NonogramTechnique, line: IntArray, vararg blocks: Int): List<Int> =
        assertNotNull(nonogramLineValues(technique, line, blocks)).toList()

    @Test
    fun `freebie fills a zero-slack line from its clue alone`() {
        assertEquals(listOf(1, 1, 1, 1, 0, 1, 1, 1, 1, 1), values(NonogramTechnique.FREEBIE, IntArray(10) { u }, 4, 5))
    }

    @Test
    fun `freebie leaves a line with slack untouched`() {
        assertEquals(List(10) { u }, values(NonogramTechnique.FREEBIE, IntArray(10) { u }, 7))
    }

    @Test
    fun `overlap fills the middle a long block covers wherever it slides`() {
        assertEquals(listOf(u, u, u, 1, 1, 1, 1, u, u, u), values(NonogramTechnique.OVERLAP, IntArray(10) { u }, 7))
    }

    @Test
    fun `edge push pins a block to a filled cell near the edge and empties the cells it cannot reach`() {
        val line = intArrayOf(u, FILLED, u, u, u, u, u, u, u, u)
        assertEquals(listOf(u, 1, 1, u, 0, 0, 0, 0, 0, 0), values(NonogramTechnique.EDGE_PUSH, line, 3))
    }

    @Test
    fun `edge push finds nothing when a filled cell could belong to either block`() {
        val line = intArrayOf(u, u, FILLED, u, u, u)
        val found = values(NonogramTechnique.EDGE_PUSH, line, 1, 2).filterIndexed { i, v -> line[i] == u && v != u }
        assertEquals(emptyList(), found)
    }

    @Test
    fun `full line logic empties the cell no arrangement of the blocks can cover`() {
        val line = intArrayOf(u, u, FILLED, u, u, u)
        assertEquals(listOf(u, 0, 1, u, u, u), values(NonogramTechnique.FULL_LINE, line, 1, 2))
    }

    @Test
    fun `findNonogramStep takes an overlap before anything harder`() {
        val rowClues = listOf(listOf(7), listOf(3))
        val colClues = List(10) { listOf(1) }
        val blank: NonogramGrid = List(2) { List<Int?>(10) { null } }
        val step = assertNotNull(findNonogramStep(blank, rowClues, colClues))
        assertEquals(NonogramTechnique.OVERLAP, step.technique)
        assertEquals(NonogramLine(isRow = true, index = 0), step.line)
        assertEquals((3..6).map { NonogramDeduction(0, it, 1) }, step.deductions)
    }

    @Test
    fun `findNonogramStep uses edge push once the board holds a filled cell to push from`() {
        val rowClues = listOf(listOf(3), listOf(7))
        val colClues = List(10) { listOf(1) }
        val board: NonogramGrid = listOf(
            listOf(null, 1, null, null, null, null, null, null, null, null),
            listOf(0, 0, 0, 1, 1, 1, 1, 1, 1, 1),
        )
        val step = assertNotNull(findNonogramStep(board, rowClues, colClues))
        assertEquals(NonogramTechnique.EDGE_PUSH, step.technique)
        assertEquals(listOf(NonogramDeduction(0, 2, 1)) + (4..9).map { NonogramDeduction(0, it, 0) }, step.deductions)
    }

    @Test
    fun `findInvalidNonogramLine names the line that can no longer fit its clue`() {
        val board: NonogramGrid = listOf(listOf(1, 1))
        assertEquals(NonogramLine(isRow = true, index = 0), findInvalidNonogramLine(board, listOf(listOf(1)), listOf(listOf(1), listOf(1))))
    }
}
