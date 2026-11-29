package com.quietgrid.cli.nonogram

import com.quietgrid.cli.GenerationState
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.nonogram.analyzeNonogramEntry
import com.quietgrid.engine.nonogram.classifyNonogramDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.random.Random

class NonogramGeneratorTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun assertSeededPuzzle(difficulty: Difficulty, rows: Int, cols: Int, seed: Int) {
        assertTrue("${rows}x$cols is not a $difficulty size", (rows to cols) in nonogramSizesForDifficulty(difficulty))
        val state = GenerationState(folder.root.resolve("state.json").path)
        val entry = requireNotNull(
            generateRandomNonogramPuzzle(rows, cols, difficulty, "n", state, maxAttempts = 2000, random = Random(seed)),
        ) { "seed $seed made no $difficulty ${rows}x$cols puzzle" }
        assertEquals(rows, entry.rows)
        assertEquals(cols, entry.cols)
        val metrics = requireNotNull(analyzeNonogramEntry(entry)) {
            "line logic cannot reach the stored solution, so the clues allow another answer"
        }
        assertEquals(difficulty, classifyNonogramDifficulty(rows, cols, metrics))
        assertEquals(difficulty.key, entry.difficulty)
    }

    @Test
    fun `seeded easy 10x5 puzzle has one answer by line logic and grades easy`() {
        assertSeededPuzzle(Difficulty.EASY, 10, 5, seed = 28)
    }

    @Test
    fun `seeded medium 10x5 puzzle has one answer by line logic and grades medium`() {
        assertSeededPuzzle(Difficulty.MEDIUM, 10, 5, seed = 1)
    }

    @Test
    fun `seeded hard 10x10 puzzle has one answer by line logic and grades hard`() {
        assertSeededPuzzle(Difficulty.HARD, 10, 10, seed = 1)
    }

    @Test
    fun `seeded expert 10x10 puzzle has one answer by line logic and grades expert`() {
        assertSeededPuzzle(Difficulty.EXPERT, 10, 10, seed = 1)
    }
}
