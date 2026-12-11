package com.quietgrid.app.games.sudoku

import com.quietgrid.engine.sudoku.SudokuPlacementMove
import com.quietgrid.engine.sudoku.SudokuTechnique
import com.quietgrid.engine.sudoku.traceHumanSolve
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class SudokuTryItTest {

    @Test
    fun `the try-it givens solve with naked singles to the try-it solution`() {
        val trace = traceHumanSolve(SUDOKU_TRY_IT_GIVENS, listOf(SudokuTechnique.NAKED_SINGLE))
        val placed = trace.moves.filterIsInstance<SudokuPlacementMove>().associate { (it.targetRow to it.targetCol) to it.digit }

        assertTrue(trace.solved)
        assertEquals(SUDOKU_TRY_IT_STEPS.associate { it.cell to SUDOKU_TRY_IT_SOLUTION[it.cell.first][it.cell.second] }, placed)
    }

    @Test
    fun `each step's house is complete apart from its own cell once the earlier steps are filled`() {
        SUDOKU_TRY_IT_STEPS.forEachIndexed { index, step ->
            val earlier = SUDOKU_TRY_IT_STEPS.take(index).map { it.cell }.toSet()
            val open = sudokuTryItHouseCells(step).filter { (r, c) -> SUDOKU_TRY_IT_GIVENS[r][c] == null && (r to c) !in earlier }
            assertEquals(listOf(step.cell), open, "step $index")
        }
    }

    @Test
    fun `a wrong digit keeps the current step on its cell`() {
        val step = SUDOKU_TRY_IT_STEPS.first()
        val (row, col) = step.cell
        val wrong = SUDOKU_TRY_IT_GIVENS.mapIndexed { r, line ->
            line.mapIndexed { c, v -> if (r == row && c == col) SUDOKU_TRY_IT_SOLUTION[r][c]?.let { it % 4 + 1 } else v }
        }

        assertEquals(step, sudokuTryItCurrentStep(wrong))
    }

    @Test
    fun `the walkthrough ends once every step cell holds its answer`() {
        assertNull(sudokuTryItCurrentStep(SUDOKU_TRY_IT_SOLUTION))
    }
}
