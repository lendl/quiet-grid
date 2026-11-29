package com.quietgrid.engine.takuzu

import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.Test

class TakuzuSolverTest {
    @Test
    fun `countSolutions returns 1 for a fully solved valid grid`() {
        val grid: TakuzuGrid = listOf(
            listOf(0, 0, 1, 1),
            listOf(1, 1, 0, 0),
            listOf(0, 1, 0, 1),
            listOf(1, 0, 1, 0),
        )
        assertEquals(1, countSolutions(grid))
    }

    @Test
    fun `countSolutions returns 0 for an unsolvable puzzle`() {
        val grid: TakuzuGrid = listOf(
            listOf(0, 0, 0, null),
            listOf(null, null, null, null),
            listOf(null, null, null, null),
            listOf(null, null, null, null),
        )
        assertEquals(0, countSolutions(grid))
    }

    @Test
    fun `countSolutions returns greater than 1 for a nearly-blank grid capped at maxCount`() {
        val grid: TakuzuGrid = List(4) { List(4) { null } }
        assertTrue(countSolutions(grid, maxCount = 2) >= 2)
    }

    @Test
    fun `generateSolvedGrid produces a valid fully-filled uniquely-lined 6x6 grid`() {
        val grid = generateSolvedGrid(6, Random(1))
        assertNotNull(grid, "seed 1 made no grid")
        val filled = grid.map { row -> row.filterNotNull() }
        assertTrue(filled.all { it.size == 6 }, "grid has empty cells")
        assertTrue(hasUniqueLines(filled), "grid repeats a row or column")
    }
}
