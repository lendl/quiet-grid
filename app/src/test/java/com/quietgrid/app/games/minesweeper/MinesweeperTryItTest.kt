package com.quietgrid.app.games.minesweeper

import kotlin.test.assertEquals
import org.junit.Test

class MinesweeperTryItTest {

    private val flagStep = MINESWEEPER_TRY_IT_STEPS[0]
    private val openStep = MINESWEEPER_TRY_IT_STEPS[1]

    @Test
    fun `the walkthrough starts on flagging the mine`() {
        assertEquals(flagStep, minesweeperTryItCurrentStep(minesweeperTryItStart()))
    }

    @Test
    fun `flagging the mine moves the walkthrough to the safe cell`() {
        val flagged = toggleMinesweeperFlag(minesweeperTryItStart(), flagStep.cell.first, flagStep.cell.second)

        assertEquals(openStep, minesweeperTryItCurrentStep(flagged))
    }

    @Test
    fun `opening the safe cell wins and flags the mine`() {
        val board = minesweeperTryItTap(minesweeperTryItStart(), openStep.cell.first, openStep.cell.second)
        val (mineRow, mineCol) = flagStep.cell

        assertEquals(MinesweeperStatus.WON, board.status)
        assertEquals(MinesweeperCellState.FLAGGED, board.cells[mineRow][mineCol].state)
    }

    @Test
    fun `opening the mine loses`() {
        val board = minesweeperTryItTap(minesweeperTryItStart(), flagStep.cell.first, flagStep.cell.second)

        assertEquals(MinesweeperStatus.LOST, board.status)
    }

    @Test
    fun `tapping the 1 beside the flag opens the safe cell`() {
        val flagged = toggleMinesweeperFlag(minesweeperTryItStart(), flagStep.cell.first, flagStep.cell.second)
        val (row, col) = openStep.evidence.first { it != flagStep.cell }

        assertEquals(MinesweeperStatus.WON, minesweeperTryItTap(flagged, row, col).status)
    }
}
