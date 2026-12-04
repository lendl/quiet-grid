package com.quietgrid.cli.nonogram

import com.quietgrid.cli.GenerationState
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.nonogram.analyzeNonogramEntry
import com.quietgrid.engine.nonogram.buildNonogramClues
import com.quietgrid.engine.nonogram.classifyNonogramDifficulty
import com.quietgrid.engine.nonogram.countNonogramSolutions
import com.quietgrid.engine.nonogram.isDegenerateNonogramPuzzle
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class NonogramGeneratorTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun assertSeededPuzzle(difficulty: Difficulty, rows: Int, cols: Int, seed: Int) {
        assertTrue((rows to cols) in nonogramSizesForDifficulty(difficulty))
        val state = GenerationState(folder.root.resolve("state.json").path)
        val entry = assertNotNull(generateRandomNonogramPuzzle(rows, cols, difficulty, state, maxAttempts = 200, random = Random(seed)))
        assertEquals(rows, entry.rows)
        assertEquals(cols, entry.cols)
        assertEquals(difficulty.key, entry.difficulty)
        assertFalse(hasEmptyLine(entry.solution))
        val rowClues = entry.solution.map(::buildNonogramClues)
        val colClues = (0 until cols).map { c -> buildNonogramClues(entry.solution.map { it[c] }) }
        assertEquals(1, countNonogramSolutions(rowClues, colClues))
        val metrics = assertNotNull(analyzeNonogramEntry(entry))
        assertEquals(difficulty, classifyNonogramDifficulty(metrics))
        assertFalse(isDegenerateNonogramPuzzle(rows, cols, metrics))
    }

    @Test
    fun `seeded easy 10x5 puzzle has one answer and grades easy`() {
        assertSeededPuzzle(Difficulty.EASY, 10, 5, seed = 1)
    }

    @Test
    fun `seeded medium 10x5 puzzle has one answer and grades medium`() {
        assertSeededPuzzle(Difficulty.MEDIUM, 10, 5, seed = 1)
    }

    @Test
    fun `seeded hard 10x10 puzzle has one answer and grades hard`() {
        assertSeededPuzzle(Difficulty.HARD, 10, 10, seed = 1)
    }

    @Test
    fun `seeded expert 10x10 puzzle has one answer and grades expert`() {
        assertSeededPuzzle(Difficulty.EXPERT, 10, 10, seed = 1)
    }
}
