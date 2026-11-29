package com.quietgrid.cli.arrowescape

import com.quietgrid.engine.arrowescape.ArrowEscapeSolveTier
import com.quietgrid.engine.arrowescape.classifyArrowEscapeDifficulty
import com.quietgrid.engine.arrowescape.profileArrowEscapePuzzle
import com.quietgrid.engine.arrowescape.solveArrowEscape
import com.quietgrid.engine.core.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

private fun fill(seed: Int) = requireNotNull(
    fillCoverage(10, 10, ARROW_ESCAPE_FILL_PARAMS_BY_DIFFICULTY.getValue(Difficulty.HARD), 0.03, Random(seed)),
) { "seed $seed did not fill a 10x10 board" }

private fun generate(size: Int, difficulty: Difficulty, seed: Int) =
    requireNotNull(generateArrowEscapePuzzle(size, size, difficulty, Random(seed))) { "seed $seed made no $difficulty ${size}x$size puzzle" }

private val smallestExpert by lazy { generate(38, Difficulty.EXPERT, seed = 8) }

private fun smallest(difficulty: Difficulty, seed: Int) =
    if (difficulty == Difficulty.EXPERT) smallestExpert else generate(arrowEscapeSizesForDifficulty(difficulty).first(), difficulty, seed)

class ArrowEscapeGeneratorTest {
    @Test
    fun `buildPuzzleFingerprint is stable for the same pieces and unaffected by order`() {
        val pieces = fill(seed = 101).pieces
        assertEquals(buildPuzzleFingerprint(pieces), buildPuzzleFingerprint(pieces))
        assertEquals(buildPuzzleFingerprint(pieces), buildPuzzleFingerprint(pieces.reversed()))
    }

    @Test
    fun `buildPuzzleFingerprint differs for different generations`() {
        assertNotEquals(buildPuzzleFingerprint(fill(seed = 101).pieces), buildPuzzleFingerprint(fill(seed = 202).pieces))
    }

    @Test
    fun `seeded hard 20x20 entry covers the board and grades hard`() {
        val result = generate(20, Difficulty.HARD, seed = 1)
        val covered = result.pieces.sumOf { it.cells.size }
        val allowedUncovered = kotlin.math.ceil(20 * 20 * ARROW_ESCAPE_EMPTY_CELL_TOLERANCE).toInt()
        assertTrue("$covered of 400 cells covered", covered >= 20 * 20 - allowedUncovered)
        assertEquals(Difficulty.HARD, result.difficulty)
        assertTrue("dedupe key is empty", result.dedupeKey.isNotEmpty())
    }

    @Test
    fun `two seeds produce different dedupe keys`() {
        assertNotEquals(generate(13, Difficulty.MEDIUM, seed = 1).dedupeKey, generate(13, Difficulty.MEDIUM, seed = 2).dedupeKey)
    }

    @Test
    fun `every tier generates at its smallest board size and grades at that tier`() {
        Difficulty.entries.forEach { difficulty ->
            val size = arrowEscapeSizesForDifficulty(difficulty).first()
            val generated = smallest(difficulty, seed = size * 10 + difficulty.ordinal)
            val profile = profileArrowEscapePuzzle(generated.pieces, size, size)
            assertEquals("$difficulty $size", difficulty, classifyArrowEscapeDifficulty(profile))
            assertEquals("$difficulty $size stored profile", generated.profile, profile)
        }
    }

    @Test
    fun `seeded expert puzzle is mostly blocked at the start`() {
        val profile = smallestExpert.profile
        assertTrue("border exit share ${profile.borderExitShare} above 0.15", profile.borderExitShare <= 0.15)
        assertTrue("mean blockers ${profile.meanBlockers} below 2", profile.meanBlockers >= 2.0)
    }

    @Test
    fun `generated puzzles across all difficulties never require tier 5 or 6 reasoning`() {
        Difficulty.entries.forEach { difficulty ->
            val generated = smallest(difficulty, seed = difficulty.ordinal * 500 + 1)
            val result = solveArrowEscape(generated.pieces, generated.rows, generated.cols)
            assertTrue("$difficulty puzzle is not solvable", result.solvable)
            val tier = requireNotNull(result.highestTier)
            assertTrue("$difficulty needs $tier", tier.ordinal <= ArrowEscapeSolveTier.BOTTLENECK.ordinal)
        }
    }
}
