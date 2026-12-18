package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.countCryptarithmSolutions
import com.quietgrid.engine.cryptarithm.gradeCryptarithm
import com.quietgrid.engine.cryptarithm.isCryptarithmSolved
import com.quietgrid.engine.cryptarithm.toCharDigits
import com.quietgrid.engine.cryptarithm.toPuzzle
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val EASY_SEED = 2L
private const val MEDIUM_SEED = 178L
private const val HARD_SEED = 141L
private const val EXPERT_SEED = 4L

private val words = CryptarithmWordList(listOf("HI", "SEE", "OF", "SO", "SAD", "AGO", "OR", "LUCK", "MOTOR", "PACK", "ROYAL"))

private fun accepted(difficulty: Difficulty, seed: Long): CryptarithmPuzzleEntry =
    assertIs<CryptarithmAttempt.Accepted>(attemptCryptarithmWordSum(difficulty, words, Random(seed))).entry

private fun assertGeneratedInto(difficulty: Difficulty, seed: Long) {
    val entry = accepted(difficulty, seed)
    val grading = gradeCryptarithm(entry)
    assertEquals(difficulty.key, grading.grade)
    assertTrue(grading.shapeOk)
    assertEquals(1, countCryptarithmSolutions(entry.toPuzzle(), cap = 2))
    assertTrue(isCryptarithmSolved(entry.toPuzzle(), entry.solution.toCharDigits()))
    assertEquals(emptyList(), cryptarithmShapeProblems(entry) { words })
}

class CryptarithmWordSumGeneratorTest {
    @Test
    fun `a seeded easy word sum is easy, unique and solvable`() = assertGeneratedInto(Difficulty.EASY, EASY_SEED)

    @Test
    fun `a seeded medium word sum is medium, unique and solvable`() = assertGeneratedInto(Difficulty.MEDIUM, MEDIUM_SEED)

    @Test
    fun `a seeded hard word sum is hard, unique and solvable`() = assertGeneratedInto(Difficulty.HARD, HARD_SEED)

    @Test
    fun `a seeded expert word sum is expert, unique and solvable`() = assertGeneratedInto(Difficulty.EXPERT, EXPERT_SEED)

    @Test
    fun `a word sum line puts two words above the line and one below`() {
        val line = "HI + I = SEE"
        assertEquals(listOf("HI", "I", "SEE"), cryptarithmWordSumWords(CryptarithmPuzzleEntry("t", "easy", "lines", lines = listOf(line), solution = emptyMap())))
    }

    @Test
    fun `a word outside the word list is a shape problem`() {
        val entry = CryptarithmPuzzleEntry(
            "t", "easy", "lines", lines = listOf("HI + I = SXX"),
            solution = mapOf("H" to 9, "I" to 5, "S" to 1, "X" to 0),
        )
        assertTrue("SXX is not in the word list" in cryptarithmShapeProblems(entry) { words })
    }
}
