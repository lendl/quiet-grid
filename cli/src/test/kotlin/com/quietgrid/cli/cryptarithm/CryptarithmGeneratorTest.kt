package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LETTERS
import com.quietgrid.engine.cryptarithm.CryptarithmEquation
import com.quietgrid.engine.cryptarithm.CryptarithmLineStatus
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.cryptarithmLineStatus
import com.quietgrid.engine.cryptarithm.equations
import com.quietgrid.engine.cryptarithm.gradeCryptarithm
import com.quietgrid.engine.cryptarithm.parseCryptarithmEquation
import com.quietgrid.engine.cryptarithm.isCryptarithmSolved
import com.quietgrid.engine.cryptarithm.isCryptarithmWordToken
import com.quietgrid.engine.cryptarithm.toCharDigits
import com.quietgrid.engine.cryptarithm.toPuzzle
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val EASY_SEED = 2L
private const val MEDIUM_LINES_SEED = 5L
private const val MEDIUM_GRID_SEED = 2L
private const val SEED_EQUATION_SEED = 1L

private const val GIVE_AWAY_MEDIUM_SEED = 1L
private const val GIVE_AWAY_EXPERT_LINES_SEED = 10L
private const val GIVE_AWAY_EXPERT_GRID_SEED = 33L

private fun accepted(difficulty: Difficulty, layout: String, seed: Long): CryptarithmPuzzleEntry =
    assertIs<CryptarithmAttempt.Accepted>(attemptCryptarithm(difficulty, layout, CryptarithmTierUsage.EMPTY, "t", Random(seed))).entry

private fun giveAways(entry: CryptarithmPuzzleEntry): List<CryptarithmEquation> =
    entry.equations().filter { isCryptarithmGiveAway(it, entry.solution.toCharDigits()) }

class CryptarithmGeneratorTest {
    @Test
    fun `a seeded easy puzzle is easy, shaped and answerable`() {
        val entry = accepted(Difficulty.EASY, CRYPTARITHM_LAYOUT_LINES, EASY_SEED)
        val grading = gradeCryptarithm(entry)
        assertTrue(entry.lines.size in 2..3)
        assertTrue(entry.solution.keys.all { it.single() in CRYPTARITHM_LETTERS })
        assertEquals(2, entry.givens.size)
        assertEquals("easy", grading.grade)
        assertTrue(grading.shapeOk)
        assertTrue(isCryptarithmSolved(entry.toPuzzle(), entry.solution.toCharDigits()))
    }

    @Test
    fun `a seeded medium lines puzzle is medium with at most one trick`() {
        val grading = gradeCryptarithm(accepted(Difficulty.MEDIUM, CRYPTARITHM_LAYOUT_LINES, MEDIUM_LINES_SEED))
        assertEquals("medium", grading.grade)
        assertTrue(grading.profile.trickSteps <= 1)
    }

    @Test
    fun `a seeded medium grid puzzle uses only plus and minus`() {
        val entry = accepted(Difficulty.MEDIUM, CRYPTARITHM_LAYOUT_GRID, MEDIUM_GRID_SEED)
        val operators = entry.grid.flatten().filter { it.isNotBlank() && it != "=" && !isCryptarithmWordToken(it) }.toSet()
        assertEquals(5, entry.grid.size)
        assertTrue(operators.all { it == "+" || it == "-" })
        assertEquals("medium", gradeCryptarithm(entry).grade)
    }

    @Test
    fun `a seeded medium lines puzzle has no give-away line`() {
        assertEquals(emptyList(), giveAways(accepted(Difficulty.MEDIUM, CRYPTARITHM_LAYOUT_LINES, GIVE_AWAY_MEDIUM_SEED)))
    }

    @Test
    fun `a seeded expert lines puzzle has no give-away line`() {
        assertEquals(emptyList(), giveAways(accepted(Difficulty.EXPERT, CRYPTARITHM_LAYOUT_LINES, GIVE_AWAY_EXPERT_LINES_SEED)))
    }

    @Test
    fun `a seeded expert grid puzzle has no give-away equation`() {
        assertEquals(emptyList(), giveAways(accepted(Difficulty.EXPERT, CRYPTARITHM_LAYOUT_GRID, GIVE_AWAY_EXPERT_GRID_SEED)))
    }

    @Test
    fun `a seed equation is true under the answer`() {
        val shape = cryptarithmTierShape(Difficulty.EXPERT, CRYPTARITHM_LAYOUT_LINES)
        for (seed in cryptarithmSeedsFor(Difficulty.EXPERT)) {
            val answer = mutableMapOf<Char, Int>()
            val line = seedEquation(seed, answer, shape, Random(SEED_EQUATION_SEED))
            val status = line?.let { cryptarithmLineStatus(parseCryptarithmEquation(it), answer) }
            assertEquals(CryptarithmLineStatus.TRUE, status, "seed $seed gave $line")
        }
    }
}
