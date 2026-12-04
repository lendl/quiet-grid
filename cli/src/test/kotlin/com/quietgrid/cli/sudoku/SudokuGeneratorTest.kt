package com.quietgrid.cli.sudoku

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.sudoku.gradeSudoku
import kotlin.random.Random
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class SudokuGeneratorTest {
    private fun assertGeneratedAs(difficulty: Difficulty, seed: Int, givenRange: IntRange) {
        val entry = assertNotNull(generateSudokuPuzzle(difficulty, "s9", Random(seed)))
        assertEquals(difficulty.key, entry.difficulty)
        assertEquals(difficulty, gradeSudoku(entry.givens)?.difficulty)
        assertEquals(1, countSudokuSolutions(entry.givens, limit = 2))
        val givenCount = entry.givens.sumOf { row -> row.count { it != null } }
        assertTrue(givenCount in givenRange, "$givenCount givens")
    }

    @Test
    fun `generated easy puzzle grades easy with a unique solution`() {
        assertGeneratedAs(Difficulty.EASY, seed = 1, givenRange = 36..45)
    }

    @Test
    fun `generated medium puzzle grades medium with a unique solution`() {
        assertGeneratedAs(Difficulty.MEDIUM, seed = 2, givenRange = 30..36)
    }
}
