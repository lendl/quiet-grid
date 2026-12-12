package com.quietgrid.engine.minesweeper

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test

class MinesweeperSolverTest {

    private fun solvable(board: TestLayout, row: Int, col: Int) =
        isMinesweeperSolvableWithoutGuessing(board.rows, board.cols, board.mines, board.index(row, col))

    @Test
    fun `single clues finish a board the opening leaves unfinished`() {
        val board = layout(
            ".*..",
            "....",
            "....",
        )

        assertTrue(solvable(board, 2, 3))
    }

    @Test
    fun `a fifty-fifty board needs a guess`() {
        val board = layout(
            "....",
            "*...",
        )

        assertFalse(solvable(board, 0, 3))
    }

    @Test
    fun `two overlapping clues finish a board single clues cannot`() {
        val board = layout(
            "*..*",
            "....",
            "....",
        )

        assertTrue(solvable(board, 2, 0))
    }

    @Test
    fun `the mines-left count clears tiles no clue touches`() {
        val board = layout(
            "...*.",
            "...*.",
        )

        assertTrue(solvable(board, 0, 0))
    }

    @Test
    fun `starting on a mine is never solvable`() {
        val board = layout(
            "*..",
            "...",
        )

        assertFalse(solvable(board, 0, 0))
    }

    private fun pairSteps(board: TestLayout, row: Int, col: Int) =
        countMinesweeperPairSteps(board.rows, board.cols, board.mines, board.index(row, col))

    @Test
    fun `a board single clues finish needs no pair steps`() {
        val board = layout(
            ".*..",
            "....",
            "....",
        )

        assertEquals(0, pairSteps(board, 2, 3))
    }

    @Test
    fun `a board stuck once on single clues needs one pair step`() {
        val board = layout(
            "*..*",
            "....",
            "....",
        )

        assertEquals(1, pairSteps(board, 2, 0))
    }

    @Test
    fun `two separate stuck points count as two pair steps`() {
        val board = layout(
            "*..*",
            "....",
            "....",
            "....",
            "....",
            "*..*",
        )

        assertEquals(2, pairSteps(board, 2, 0))
    }

    @Test
    fun `a board that needs a guess has no pair step count`() {
        val board = layout(
            "....",
            "*...",
        )

        assertNull(pairSteps(board, 0, 3))
    }
}
