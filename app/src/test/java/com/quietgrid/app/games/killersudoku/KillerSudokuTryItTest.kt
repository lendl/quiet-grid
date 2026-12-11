package com.quietgrid.app.games.killersudoku

import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class KillerSudokuTryItTest {

    private val solution = KILLER_SUDOKU_TRY_IT_SOLUTION
    private val digits = (1..9).toSet()

    @Test
    fun `the try-it solution keeps every row, column and box`() {
        val rows = solution.map { it.toSet() }
        val cols = (0 until 9).map { c -> solution.map { it[c] }.toSet() }
        val boxes = (0 until 9).map { b -> (0 until 9).map { i -> solution[b / 3 * 3 + i / 3][b % 3 * 3 + i % 3] }.toSet() }

        assertTrue((rows + cols + boxes).all { it == digits })
    }

    @Test
    fun `the walkthrough starts on the first step cell`() {
        assertEquals(KILLER_SUDOKU_TRY_IT_STEPS[0], killerSudokuTryItCurrentStep(KILLER_SUDOKU_TRY_IT_START))
    }

    @Test
    fun `filling every step cell ends the walkthrough`() {
        val board = KILLER_SUDOKU_TRY_IT_START.mapIndexed { r, line -> line.mapIndexed { c, _ -> solution[r][c] } }

        assertNull(killerSudokuTryItCurrentStep(board))
    }
}
