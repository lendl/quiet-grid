package com.quietgrid.app.games.hexminesweeper

import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.minesweeper.MinesweeperGridShape
import com.quietgrid.engine.minesweeper.isMinesweeperSolvableWithoutGuessing
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class HexMinesweeperRulesTest {

    private fun layoutBoard(vararg lines: String, hidden: (Int, Int) -> Boolean = { _, _ -> true }): HexMinesweeperBoard {
        val cols = lines[0].length
        val mines = BooleanArray(lines.size * cols) { lines[it / cols][it % cols] == '*' }
        return hexMinesweeperBoardFromMines(lines.size, cols, mines) { r, c ->
            if (hidden(r, c)) HexMinesweeperCellState.HIDDEN else HexMinesweeperCellState.REVEALED
        }
    }

    private val smallPuzzle = HexMinesweeperPuzzle(difficulty = Difficulty.EASY.key, rows = 3, cols = 4, mines = 1)

    private fun assertFirstRevealDealsTier(difficulty: Difficulty, seed: Int) {
        val puzzle = createHexMinesweeperPuzzle(difficulty)
        val rules = hexMinesweeperDealRules(difficulty)
        val row = puzzle.rows / 2
        val col = puzzle.cols / 2

        val board = revealHexMinesweeperCell(createHexMinesweeperBoard(puzzle), puzzle, row, col, Random(seed))

        val mines = BooleanArray(puzzle.rows * puzzle.cols) { board.cells[it / puzzle.cols][it % puzzle.cols].isMine }
        val opened = board.cells.sumOf { line -> line.count { it.state == HexMinesweeperCellState.REVEALED } }
        val cells = puzzle.rows * puzzle.cols
        assertEquals(rules.mineCount, mines.count { it })
        assertTrue(hexMinesweeperNeighbors(board, row, col).none { (r, c) -> board.cells[r][c].isMine })
        assertTrue(opened >= floor(cells * (rules.openingMinRatio ?: 0.0)), "opened $opened")
        rules.openingMaxRatio?.let { assertTrue(opened <= ceil(cells * it), "opened $opened") }
        assertTrue(isMinesweeperSolvableWithoutGuessing(puzzle.rows, puzzle.cols, mines, row * puzzle.cols + col, MinesweeperGridShape.HEX))
    }

    @Test
    fun `the first Easy reveal deals a no-guess board with a wide opening`() = assertFirstRevealDealsTier(Difficulty.EASY, 1)

    @Test
    fun `the first Medium reveal deals a no-guess board with a medium opening`() = assertFirstRevealDealsTier(Difficulty.MEDIUM, 1)

    @Test
    fun `the first Hard reveal deals a no-guess board with a small opening`() = assertFirstRevealDealsTier(Difficulty.HARD, 1)

    @Test
    fun `the first Expert reveal deals a no-guess board with a small opening`() = assertFirstRevealDealsTier(Difficulty.EXPERT, 1)

    @Test
    fun `cells count mines on their six hex neighbours`() {
        val board = layoutBoard(".*..", "....", "....")

        assertEquals(1, board.cells[1][0].adjacentMines)
        assertEquals(1, board.cells[1][1].adjacentMines)
        assertEquals(0, board.cells[1][2].adjacentMines)
    }

    @Test
    fun `revealing a zero opens the area around it and stops at numbers`() {
        val board = layoutBoard(".*..", "....", "....")

        val result = revealHexMinesweeperCell(board, smallPuzzle, 2, 3)

        assertEquals(HexMinesweeperCellState.HIDDEN, result.cells[0][0].state)
        assertEquals(HexMinesweeperCellState.REVEALED, result.cells[1][0].state)
        assertEquals(HexMinesweeperStatus.PLAYING, result.status)
    }

    @Test
    fun `revealing the last safe cell wins`() {
        val board = layoutBoard(".*..", "....", "....") { r, c -> r == 0 && c <= 1 }

        assertEquals(HexMinesweeperStatus.WON, revealHexMinesweeperCell(board, smallPuzzle, 0, 0).status)
    }

    @Test
    fun `revealing a mine loses and shows every mine`() {
        val board = layoutBoard(".*.*", "....", "....")

        val result = revealHexMinesweeperCell(board, smallPuzzle, 0, 1)

        assertEquals(HexMinesweeperStatus.LOST, result.status)
        assertEquals(HexMinesweeperCellState.REVEALED, result.cells[0][3].state)
    }

    @Test
    fun `a flagged cell does not open`() {
        val board = toggleHexMinesweeperFlag(layoutBoard(".*..", "....", "...."), 2, 3)

        assertEquals(HexMinesweeperCellState.FLAGGED, revealHexMinesweeperCell(board, smallPuzzle, 2, 3).cells[2][3].state)
    }

    @Test
    fun `tapping a number whose mine is flagged opens its other hidden neighbours`() {
        val board = toggleHexMinesweeperFlag(layoutBoard(".*..", "....", "....") { r, c -> r == 0 && c <= 1 }, 0, 1)

        val result = chordHexMinesweeperCell(board, 1, 0)

        assertEquals(HexMinesweeperCellState.REVEALED, result.cells[0][0].state)
        assertEquals(HexMinesweeperStatus.WON, result.status)
    }

    @Test
    fun `tapping a number with a wrong flag opens the mine`() {
        val board = toggleHexMinesweeperFlag(layoutBoard(".*..", "....", "....") { r, c -> r == 0 && c <= 1 }, 0, 0)

        assertEquals(HexMinesweeperStatus.LOST, chordHexMinesweeperCell(board, 1, 0).status)
    }

    @Test
    fun `a revealed cell cannot be flagged`() {
        val board = layoutBoard(".*..", "....", "....") { _, _ -> false }

        assertEquals(board, toggleHexMinesweeperFlag(board, 2, 2))
    }

    @Test
    fun `flagging twice removes the flag`() {
        val board = layoutBoard(".*..", "....", "....")

        val result = toggleHexMinesweeperFlag(toggleHexMinesweeperFlag(board, 0, 0), 0, 0)

        assertFalse(result.cells[0][0].state == HexMinesweeperCellState.FLAGGED)
    }
}
