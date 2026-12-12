package com.quietgrid.app.games.hexminesweeper

import kotlin.test.assertEquals
import org.junit.Test

class HexMinesweeperTryItTest {

    private val flagStep = HEX_MINESWEEPER_TRY_IT_STEPS[0]
    private val openStep = HEX_MINESWEEPER_TRY_IT_STEPS[1]

    @Test
    fun `every revealed cell next to a hidden one shows a 1`() {
        val board = hexMinesweeperTryItStart()
        val hidden = setOf(flagStep.cell, openStep.cell)
        val border = hidden.flatMap { (r, c) -> hexMinesweeperNeighbors(board, r, c) }.toSet() - hidden

        assertEquals(setOf(1), border.map { (r, c) -> board.cells[r][c].adjacentMines }.toSet())
    }

    @Test
    fun `the flag step clue touches only the mine among hidden cells`() {
        val board = hexMinesweeperTryItStart()
        val (row, col) = flagStep.evidence.single()
        val hiddenAround = hexMinesweeperNeighbors(board, row, col).filter { (r, c) -> board.cells[r][c].state == HexMinesweeperCellState.HIDDEN }

        assertEquals(listOf(flagStep.cell), hiddenAround)
    }

    @Test
    fun `the walkthrough starts on flagging the mine`() {
        assertEquals(flagStep, hexMinesweeperTryItCurrentStep(hexMinesweeperTryItStart()))
    }

    @Test
    fun `flagging the mine moves the walkthrough to the safe cell`() {
        val flagged = toggleHexMinesweeperFlag(hexMinesweeperTryItStart(), flagStep.cell.first, flagStep.cell.second)

        assertEquals(openStep, hexMinesweeperTryItCurrentStep(flagged))
    }

    @Test
    fun `opening the safe cell wins and flags the mine`() {
        val board = hexMinesweeperTryItTap(hexMinesweeperTryItStart(), openStep.cell.first, openStep.cell.second)
        val (mineRow, mineCol) = flagStep.cell

        assertEquals(HexMinesweeperStatus.WON, board.status)
        assertEquals(HexMinesweeperCellState.FLAGGED, board.cells[mineRow][mineCol].state)
    }

    @Test
    fun `opening the mine loses`() {
        val board = hexMinesweeperTryItTap(hexMinesweeperTryItStart(), flagStep.cell.first, flagStep.cell.second)

        assertEquals(HexMinesweeperStatus.LOST, board.status)
    }
}
