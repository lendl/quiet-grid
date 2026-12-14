package com.quietgrid.engine.minesweeper

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MinesweeperHexTest {

    private fun hexNeighbors(rows: Int, cols: Int, row: Int, col: Int) =
        minesweeperNeighbors(rows, cols, row * cols + col, MinesweeperGridShape.HEX).toList()

    private fun deduce(board: TestLayout, view: IntArray) =
        findMinesweeperSafeDeduction(board.rows, board.cols, board.mineCount, view, MinesweeperGridShape.HEX)

    private fun hintStep(board: TestLayout, view: IntArray, flagged: Set<Int>) =
        findMinesweeperHintStep(board.rows, board.cols, board.mineCount, view, flagged, MinesweeperGridShape.HEX)

    private fun openedView(board: TestLayout, row: Int, col: Int): IntArray =
        board.hiddenView().also { board.reveal(it, board.index(row, col)) }

    private fun solvable(board: TestLayout, row: Int, col: Int) =
        isMinesweeperSolvableWithoutGuessing(board.rows, board.cols, board.mines, board.index(row, col), MinesweeperGridShape.HEX)

    @Test
    fun `an odd row cell touches the two cells above and below on its right`() {
        assertEquals(listOf(1, 2, 4, 6, 9, 10), hexNeighbors(4, 4, 1, 1))
    }

    @Test
    fun `an even row cell touches the two cells above and below on its left`() {
        assertEquals(listOf(4, 5, 8, 10, 12, 13), hexNeighbors(4, 4, 2, 1))
    }

    @Test
    fun `corner cells keep only the neighbours inside the board`() {
        assertEquals(listOf(1, 4), hexNeighbors(4, 4, 0, 0))
        assertEquals(listOf(2, 6, 7), hexNeighbors(4, 4, 0, 3))
        assertEquals(listOf(8, 9, 13), hexNeighbors(4, 4, 3, 0))
        assertEquals(listOf(11, 14), hexNeighbors(4, 4, 3, 3))
    }

    @Test
    fun `hex neighbours are mutual`() {
        val rows = 5
        val cols = 6
        for (cell in 0 until rows * cols) {
            for (neighbor in minesweeperNeighbors(rows, cols, cell, MinesweeperGridShape.HEX)) {
                assertTrue(cell in minesweeperNeighbors(rows, cols, neighbor, MinesweeperGridShape.HEX), "$cell and $neighbor")
            }
        }
    }

    @Test
    fun `a hex clue whose mine is known clears its other tile`() {
        val board = hexLayout(
            ".*..",
            "....",
            "....",
        )

        val deduction = assertNotNull(deduce(board, openedView(board, 2, 3)))

        assertEquals(MinesweeperTechnique.CLUE_COUNT, deduction.technique)
        assertEquals(listOf(board.index(1, 0)), deduction.clues)
        assertEquals(listOf(board.index(0, 0)), deduction.safe)
    }

    @Test
    fun `a hint step flags an unflagged mine before using it to clear a tile`() {
        val board = hexLayout(
            ".*..",
            "....",
            "....",
        )

        val step = assertNotNull(hintStep(board, openedView(board, 2, 3), flagged = emptySet()))

        assertTrue(step.flagsMines)
        assertEquals(listOf(board.index(0, 1)), step.deduction.mines)
    }

    @Test
    fun `a hint step clears a tile once the mine it relies on is flagged`() {
        val board = hexLayout(
            ".*..",
            "....",
            "....",
        )

        val step = assertNotNull(hintStep(board, openedView(board, 2, 3), flagged = setOf(board.index(0, 1))))

        assertFalse(step.flagsMines)
        assertEquals(listOf(board.index(0, 0)), step.deduction.safe)
        assertEquals(listOf(board.index(0, 1)), step.knownMines)
    }

    @Test
    fun `following hint steps clears a no-guess hex board without leaning on unflagged mines`() {
        val random = Random(1)
        val start = random.nextInt(11 * 18)
        val board = randomLayout(18, 11, 36, start, random, MinesweeperGridShape.HEX)
        val view = board.hiddenView()
        val flagged = mutableSetOf<Int>()
        board.reveal(view, start)
        while (!board.isCleared(view)) {
            val step = assertNotNull(hintStep(board, view, flagged), "ran out of hint steps")
            assertTrue(step.knownMines.all { it in flagged })
            for (cell in step.deduction.mines) {
                assertTrue(board.mines[cell], "flagged the safe tile $cell")
                flagged.add(cell)
            }
            for (cell in step.deduction.safe) {
                assertFalse(board.mines[cell], "deduced the mine at $cell as safe")
                board.reveal(view, cell)
            }
        }
    }

    @Test
    fun `two overlapping hex clues read together clear a tile`() {
        val board = hexLayout(
            "......",
            "......",
            ".**...",
            ".**...",
            "......",
        )
        val hidden = listOf(board.index(2, 1), board.index(2, 2), board.index(3, 1), board.index(3, 2), board.index(4, 0), board.index(4, 1))
        val view = IntArray(board.size) { if (it in hidden) MINESWEEPER_HIDDEN else board.number(it) }

        val deduction = assertNotNull(deduce(board, view))

        assertEquals(MinesweeperTechnique.CLUE_PAIR, deduction.technique)
        assertEquals(listOf(board.index(3, 0), board.index(4, 2)), deduction.clues)
        assertEquals(listOf(board.index(4, 0)), deduction.safe)
    }

    @Test
    fun `the mines-left count clears hex tiles no clue touches`() {
        val board = hexLayout(
            "...*.",
            "...*.",
        )

        val deduction = assertNotNull(deduce(board, openedView(board, 0, 0)))

        assertEquals(MinesweeperTechnique.MINE_COUNT, deduction.technique)
        assertEquals(listOf(board.index(0, 4), board.index(1, 4)), deduction.safe)
    }

    @Test
    fun `a hex fifty-fifty needs a guess`() {
        val board = hexLayout(
            "....",
            "....",
            "..*.",
            ".**.",
        )

        assertFalse(solvable(board, 0, 1))
        assertNull(deduce(board, openedView(board, 0, 1)))
    }

    @Test
    fun `a no-guess hex board has a safe deduction at every step of a play-through`() {
        val random = Random(1)
        val start = random.nextInt(11 * 18)
        val board = randomLayout(18, 11, 36, start, random, MinesweeperGridShape.HEX)
        assertTrue(isMinesweeperSolvableWithoutGuessing(board.rows, board.cols, board.mines, start, MinesweeperGridShape.HEX))
        val view = board.hiddenView()
        board.reveal(view, start)
        while (!board.isCleared(view)) {
            val deduction = assertNotNull(deduce(board, view), "ran out of deductions")
            for (cell in deduction.safe) {
                assertFalse(board.mines[cell], "deduced the mine at $cell as safe")
                board.reveal(view, cell)
            }
        }
    }
}
