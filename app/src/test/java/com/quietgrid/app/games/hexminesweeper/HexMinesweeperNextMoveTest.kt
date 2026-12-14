package com.quietgrid.app.games.hexminesweeper

import com.quietgrid.engine.minesweeper.MinesweeperTechnique
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.junit.Test

class HexMinesweeperNextMoveTest {

    private fun board(vararg lines: String, hidden: Set<Pair<Int, Int>>, flagged: Set<Pair<Int, Int>> = emptySet()): HexMinesweeperBoard {
        val cols = lines[0].length
        val mines = BooleanArray(lines.size * cols) { lines[it / cols][it % cols] == '*' }
        return hexMinesweeperBoardFromMines(lines.size, cols, mines) { r, c ->
            when (r to c) {
                in flagged -> HexMinesweeperCellState.FLAGGED
                in hidden -> HexMinesweeperCellState.HIDDEN
                else -> HexMinesweeperCellState.REVEALED
            }
        }
    }

    @Test
    fun `an unflagged mine a clue relies on is pointed out to flag first`() {
        val board = board(".*..", "....", "....", hidden = setOf(0 to 0, 0 to 1))

        val hint = assertIs<HexMinesweeperDeductionHint>(getHexMinesweeperHint(board))

        assertTrue(hint.flagsMines)
        assertEquals(setOf(0 to 1), hint.targetCells)
    }

    @Test
    fun `a clue whose mine is flagged points at its other hidden cell`() {
        val board = board(".*..", "....", "....", hidden = setOf(0 to 0), flagged = setOf(0 to 1))

        val hint = assertIs<HexMinesweeperDeductionHint>(getHexMinesweeperHint(board))

        assertEquals(MinesweeperTechnique.CLUE_COUNT, hint.technique)
        assertFalse(hint.flagsMines)
        assertEquals(1 to 0, hint.clueCell)
        assertEquals(setOf(0 to 0), hint.targetCells)
        assertEquals(setOf(1 to 0, 0 to 1), hint.evidenceCells)
    }

    @Test
    fun `two overlapping clues with their mines flagged point at the cell they clear together`() {
        val board = board(
            "......",
            "......",
            ".**...",
            ".**...",
            "......",
            hidden = setOf(2 to 2, 3 to 1, 4 to 0, 4 to 1),
            flagged = setOf(2 to 1, 3 to 2),
        )

        val hint = assertIs<HexMinesweeperDeductionHint>(getHexMinesweeperHint(board))

        assertEquals(MinesweeperTechnique.CLUE_PAIR, hint.technique)
        assertEquals(3 to 0, hint.clueCell)
        assertEquals(4 to 2, hint.secondClueCell)
        assertEquals(setOf(4 to 0), hint.targetCells)
    }

    @Test
    fun `a fifty-fifty gives the guess hint`() {
        val board = board("....", "....", "..*.", ".**.", hidden = setOf(2 to 2, 3 to 1, 3 to 2, 3 to 3))

        assertEquals(HexMinesweeperGuessHint, getHexMinesweeperHint(board))
    }

    @Test
    fun `an undealt board gives the guess hint`() {
        val board = createHexMinesweeperBoard(createHexMinesweeperPuzzle(com.quietgrid.app.core.Difficulty.EASY))

        assertEquals(HexMinesweeperGuessHint, getHexMinesweeperHint(board))
    }
}
