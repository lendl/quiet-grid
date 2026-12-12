package com.quietgrid.engine.minesweeper

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MinesweeperDealTest {

    private val rows = 18
    private val cols = 11
    private val start = 5 * 11 + 5
    private val rules = MinesweeperDealRules(mineCount = 44, openingMinRatio = 0.03, openingMaxRatio = 0.10, retryLimit = 3000)
    private val mines = dealMinesweeperMines(rows, cols, start, rules, MinesweeperGridShape.HEX, Random(7))
    private val board = TestLayout(rows, cols, mines, MinesweeperGridShape.HEX)

    @Test
    fun `a hex deal places the asked number of mines away from the first tap and its neighbours`() {
        assertEquals(44, board.mineCount)
        assertTrue((board.neighbors(start) + start).none { mines[it] })
    }

    @Test
    fun `a hex deal opens within the asked share of the board`() {
        val view = board.hiddenView().also { board.reveal(it, start) }
        val opened = view.count { it != MINESWEEPER_HIDDEN }

        assertTrue(opened in 5..20, "opened $opened")
    }

    @Test
    fun `a hex deal needs no guess from the first tap`() {
        assertTrue(isMinesweeperSolvableWithoutGuessing(rows, cols, mines, start, MinesweeperGridShape.HEX))
    }
}
