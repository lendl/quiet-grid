package com.quietgrid.cli.arrowescape

import com.quietgrid.engine.arrowescape.ArrowEscapeSolveTier
import com.quietgrid.engine.arrowescape.classifyArrowEscapeDifficulty
import com.quietgrid.engine.arrowescape.profileArrowEscapePuzzle
import com.quietgrid.engine.arrowescape.solveArrowEscape
import com.quietgrid.engine.core.Difficulty
import kotlin.random.Random
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

private fun fill(seed: Int) = requireNotNull(
    fillCoverage(10, 10, ARROW_ESCAPE_FILL_PARAMS_BY_DIFFICULTY.getValue(Difficulty.HARD), 0.03, Random(seed)),
) { "seed $seed did not fill a 10x10 board" }

private fun generate(size: Int, difficulty: Difficulty, seed: Int) =
    requireNotNull(generateArrowEscapePuzzle(size, size, difficulty, Random(seed))) { "seed $seed made no $difficulty ${size}x$size puzzle" }

private val smallestExpert by lazy { generate(38, Difficulty.EXPERT, seed = 8) }

private fun smallest(difficulty: Difficulty, seed: Int) =
    if (difficulty == Difficulty.EXPERT) smallestExpert else generate(arrowEscapeSizesForDifficulty(difficulty).first(), difficulty, seed)

private val smallestByTier by lazy {
    Difficulty.entries.associateWith { difficulty ->
        val size = arrowEscapeSizesForDifficulty(difficulty).first()
        size to smallest(difficulty, seed = size * 10 + difficulty.ordinal)
    }
}

private val hard20 by lazy { generate(20, Difficulty.HARD, seed = 1) }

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
    fun `a seeded hard 20x20 entry covers the board within the empty-cell tolerance`() {
        val covered = hard20.pieces.sumOf { it.cells.size }
        val allowedUncovered = kotlin.math.ceil(20 * 20 * ARROW_ESCAPE_EMPTY_CELL_TOLERANCE).toInt()
        assertTrue(covered >= 20 * 20 - allowedUncovered, "$covered of 400 cells covered")
    }

    @Test
    fun `a seeded hard 20x20 entry is labelled hard`() {
        assertEquals(Difficulty.HARD, hard20.difficulty)
    }

    @Test
    fun `two seeds produce different dedupe keys`() {
        assertNotEquals(generate(13, Difficulty.MEDIUM, seed = 1).dedupeKey, generate(13, Difficulty.MEDIUM, seed = 2).dedupeKey)
    }

    @Test
    fun `every tier generates at its smallest board size and grades at that tier`() {
        smallestByTier.forEach { (difficulty, sized) ->
            val (size, generated) = sized
            assertEquals("$difficulty $size", difficulty, classifyArrowEscapeDifficulty(profileArrowEscapePuzzle(generated.pieces, size, size)))
        }
    }

    @Test
    fun `every tier stores the profile it was graded on`() {
        smallestByTier.forEach { (difficulty, sized) ->
            val (size, generated) = sized
            assertEquals("$difficulty $size", generated.profile, profileArrowEscapePuzzle(generated.pieces, size, size))
        }
    }

    @Test
    fun `seeded expert puzzle is mostly blocked at the start`() {
        val profile = smallestExpert.profile
        assertTrue(profile.borderExitShare <= 0.15, "border exit share ${profile.borderExitShare} above 0.15")
        assertTrue(profile.meanBlockers >= 2.0, "mean blockers ${profile.meanBlockers} below 2")
    }

    @Test
    fun `generated puzzles on every tier are solvable`() {
        smallestByTier.forEach { (difficulty, sized) ->
            val generated = sized.second
            assertTrue(solveArrowEscape(generated.pieces, generated.rows, generated.cols).solvable, "$difficulty")
        }
    }

    @Test
    fun `generated puzzles on every tier never require tier 5 or 6 reasoning`() {
        smallestByTier.forEach { (difficulty, sized) ->
            val generated = sized.second
            val tier = assertNotNull(solveArrowEscape(generated.pieces, generated.rows, generated.cols).highestTier, "$difficulty")
            assertTrue(tier.ordinal <= ArrowEscapeSolveTier.BOTTLENECK.ordinal, "$difficulty needs $tier")
        }
    }
}
