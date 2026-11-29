package com.quietgrid.cli.takuzu

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.takuzu.analyzeTakuzuDifficulty
import com.quietgrid.engine.takuzu.classifyTakuzuDifficulty
import com.quietgrid.engine.takuzu.computeTakuzuDifficultyScore
import com.quietgrid.engine.takuzu.countSolutions
import com.quietgrid.engine.takuzu.decodePuzzleBoard
import com.quietgrid.engine.takuzu.decodeSolution
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.random.Random

class TakuzuGeneratorTest {
    private fun assertSeededPuzzle(size: Int, difficulty: Difficulty, seed: Int) {
        val entry = requireNotNull(generateTakuzuPuzzle(size, difficulty, idPrefix = "t", random = Random(seed))) {
            "seed $seed made no $difficulty ${size}x$size puzzle"
        }
        assertEquals(size, entry.size)
        val givens = decodePuzzleBoard(entry.solution, entry.mask, size)
        assertEquals(1, countSolutions(givens))
        val metrics = analyzeTakuzuDifficulty(givens, decodeSolution(entry.solution, size))
        assertEquals(difficulty, classifyTakuzuDifficulty(size, metrics, computeTakuzuDifficultyScore(size, metrics)))
    }

    @Test
    fun `seeded easy 6x6 puzzle has one solution and grades easy`() {
        assertSeededPuzzle(6, Difficulty.EASY, seed = 1)
    }

    @Test
    fun `seeded medium 6x6 puzzle has one solution and grades medium`() {
        assertSeededPuzzle(6, Difficulty.MEDIUM, seed = 1)
    }

    @Test
    fun `seeded hard 8x8 puzzle has one solution and grades hard`() {
        assertSeededPuzzle(8, Difficulty.HARD, seed = 2)
    }

    @Test
    fun `seeded expert 10x10 puzzle has one solution and grades expert`() {
        assertSeededPuzzle(10, Difficulty.EXPERT, seed = 1)
    }

    @Test
    fun `generateTakuzuPuzzle rejects unsupported sizes`() {
        assertThrows(IllegalArgumentException::class.java) {
            generateTakuzuPuzzle(size = 7, targetDifficulty = Difficulty.EASY, idPrefix = "t")
        }
    }
}
