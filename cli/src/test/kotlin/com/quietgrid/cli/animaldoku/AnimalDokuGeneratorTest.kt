package com.quietgrid.cli.animaldoku

import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry
import com.quietgrid.engine.animaldoku.classifyAnimalDokuPuzzle
import com.quietgrid.engine.animaldoku.isValidAnimalDokuRegionGrid
import com.quietgrid.engine.animaldoku.solveAnimalDoku
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.starbattle.countStarBattleSolutions
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

private val QUADRANT_REGIONS = listOf(
    listOf(0, 0, 1, 1),
    listOf(0, 0, 1, 1),
    listOf(2, 2, 3, 3),
    listOf(2, 2, 3, 3),
)

private val QUADRANT_SOLUTION = intArrayOf(1, 3, 0, 2)

private val LOPSIDED_REGIONS = listOf(
    listOf(0, 0, 2, 1),
    listOf(2, 2, 2, 1),
    listOf(2, 3, 3, 3),
    listOf(3, 3, 3, 3),
)

private fun regionSizesOf(size: Int, regions: List<List<Int>>): IntArray {
    val sizes = IntArray(size)
    for (row in 0 until size) for (col in 0 until size) sizes[regions[row][col]]++
    return sizes
}

class AnimalDokuGeneratorTest {
    private fun assertSeededPuzzle(size: Int, difficulty: Difficulty, seed: Int): AnimalDokuPuzzleEntry {
        val puzzle = requireNotNull(generateAnimalDokuPuzzle(size, difficulty, idPrefix = "ad", random = Random(seed))) {
            "seed $seed made no $difficulty size-$size puzzle"
        }
        assertEquals(size, puzzle.size)
        assertTrue(isValidAnimalDokuRegionGrid(size, puzzle.regions), "regions are not a valid grid")
        val solve = solveAnimalDoku(size, puzzle.regions)
        assertTrue(solve.solved, "technique solver cannot finish the puzzle")
        assertEquals(1, countStarBattleSolutions(size, 1, puzzle.regions))
        assertEquals(difficulty, classifyAnimalDokuPuzzle(size, puzzle.regions, solve))
        return puzzle
    }

    @Test
    fun `seeded easy size 5 puzzle has one solution and grades easy`() {
        assertSeededPuzzle(5, Difficulty.EASY, seed = 1)
    }

    @Test
    fun `seeded medium size 6 puzzle has one solution and grades medium`() {
        assertSeededPuzzle(6, Difficulty.MEDIUM, seed = 1)
    }

    @Test
    fun `seeded hard size 8 puzzle has one solution and grades hard`() {
        assertSeededPuzzle(8, Difficulty.HARD, seed = 5)
    }

    @Test
    fun `seeded expert size 9 puzzle has one solution and grades expert`() {
        assertSeededPuzzle(9, Difficulty.EXPERT, seed = 1)
    }

    @Test
    fun `seeded easy puzzle includes a single-cell freebie region`() {
        val puzzle = assertSeededPuzzle(5, Difficulty.EASY, seed = 1)
        val sizes = regionSizesOf(5, puzzle.regions)
        assertTrue(sizes.any { it == 1 }, "expected a size-1 region among ${sizes.toList()}")
    }

    @Test
    fun `generateSolutionPermutation produces a permutation with no two consecutive rows within 1 column`() {
        val perm = requireNotNull(generateSolutionPermutation(6, random = Random(1)))
        assertEquals((0..5).toSet(), perm.toSet())
        for (row in 0 until perm.size - 1) {
            assertTrue(abs(perm[row] - perm[row + 1]) >= 2, "rows $row and ${row + 1} sit in columns ${perm[row]} and ${perm[row + 1]}")
        }
    }

    @Test
    fun `growRegions produces a full valid connected region grid seeded by the solution`() {
        val random = Random(1)
        val solution = requireNotNull(generateSolutionPermutation(6, random = random))
        val regions = requireNotNull(growRegions(6, solution, random = random))
        assertTrue(isValidAnimalDokuRegionGrid(6, regions), "regions are not a valid grid")
        for (row in 0 until 6) {
            assertEquals(row, regions[row][solution[row]])
        }
    }

    @Test
    fun `growRegions with a dominant region still produces a valid grid seeded by the solution`() {
        val random = Random(1)
        val solution = requireNotNull(generateSolutionPermutation(9, random = random))
        val regions = requireNotNull(growRegions(9, solution, dominantRegion = 0, dominantTurnsPerRound = 4, random = random))
        assertTrue(isValidAnimalDokuRegionGrid(9, regions), "regions are not a valid grid")
        for (row in 0 until 9) {
            assertEquals(row, regions[row][solution[row]])
        }
    }

    @Test
    fun `boundaryMutationCandidates never shrinks a region to below the minimum region size`() {
        val sizes = regionSizesOf(4, LOPSIDED_REGIONS)
        val candidates = boundaryMutationCandidates(4, QUADRANT_SOLUTION, LOPSIDED_REGIONS, minDonorRegionSizeToPrefer = 0, minRegionSize = 5)
        assertTrue(candidates.isNotEmpty())
        for ((row, col, _) in candidates) {
            assertTrue(sizes[LOPSIDED_REGIONS[row][col]] > 5)
        }
    }

    @Test
    fun `repairRegionsTowardUniqueSolution repairs an ambiguous stuck layout into a solved one`() {
        assertFalse(solveAnimalDoku(4, QUADRANT_REGIONS).solved, "quadrant layout already solves")

        val repaired = requireNotNull(repairRegionsTowardUniqueSolution(4, QUADRANT_SOLUTION, QUADRANT_REGIONS, random = Random(1)))
        assertTrue(repaired.solveResult.solved, "repaired layout does not solve")
        assertTrue(isValidAnimalDokuRegionGrid(4, repaired.regions), "repaired regions are not a valid grid")
        assertEquals(
            (0..3).toSet(),
            (0..3).map { row -> repaired.regions[row][QUADRANT_SOLUTION[row]] }.toSet(),
        )
    }

    @Test
    fun `mutateOneBoundaryCell never reassigns a solution cell and changes exactly one cell`() {
        val random = Random(1)
        var regions = QUADRANT_REGIONS
        val originalSolutionRegions = (0..3).map { row -> regions[row][QUADRANT_SOLUTION[row]] }
        repeat(200) {
            val mutated = mutateOneBoundaryCell(4, QUADRANT_SOLUTION, regions, random = random) ?: return@repeat
            val changed = (0..3).flatMap { r -> (0..3).map { c -> r to c } }
                .filter { (r, c) -> mutated[r][c] != regions[r][c] }
            assertEquals(1, changed.size)
            val (changedRow, changedCol) = changed.single()
            assertTrue(changedCol != QUADRANT_SOLUTION[changedRow], "solution cell ($changedRow,$changedCol) changed region")
            regions = mutated
            for (row in 0..3) {
                assertEquals(originalSolutionRegions[row], regions[row][QUADRANT_SOLUTION[row]])
            }
        }
    }

    @Test
    fun `boundaryMutationCandidates only donates from regions big enough to survive the loss`() {
        val sizes = regionSizesOf(4, LOPSIDED_REGIONS)
        assertEquals(listOf(2, 2, 5, 7), sizes.toList())

        val biased = boundaryMutationCandidates(4, QUADRANT_SOLUTION, LOPSIDED_REGIONS)
        assertTrue(biased.isNotEmpty())
        for ((row, col, _) in biased) {
            assertTrue(
                sizes[LOPSIDED_REGIONS[row][col]] >= MIN_DONOR_REGION_SIZE_TO_PREFER,
                "candidate ($row,$col) donates from region ${LOPSIDED_REGIONS[row][col]} of size " +
                    "${sizes[LOPSIDED_REGIONS[row][col]]}",
            )
        }

        val unrestricted = boundaryMutationCandidates(4, QUADRANT_SOLUTION, LOPSIDED_REGIONS, minDonorRegionSizeToPrefer = 0)
        assertTrue(unrestricted.any { (row, col, _) -> sizes[LOPSIDED_REGIONS[row][col]] < MIN_DONOR_REGION_SIZE_TO_PREFER })
        assertTrue(unrestricted.size > biased.size)
    }

    @Test
    fun `mutateOneBoundaryCell never shrinks a two-cell region to one while a bigger donor exists`() {
        val random = Random(1)
        repeat(200) {
            val mutated = requireNotNull(mutateOneBoundaryCell(4, QUADRANT_SOLUTION, LOPSIDED_REGIONS, random = random))
            val sizes = regionSizesOf(4, mutated).toList()
            assertTrue(sizes.none { it == 1 }, "a region shrank to one cell: $sizes")
        }
    }

    @Test
    fun `mutateOneBoundaryCell falls back to the unrestricted pool when no donor is big enough`() {
        val mutated = requireNotNull(
            mutateOneBoundaryCell(4, QUADRANT_SOLUTION, LOPSIDED_REGIONS, minDonorRegionSizeToPrefer = 99, random = Random(1)),
        )
        val changed = (0..3).flatMap { r -> (0..3).map { c -> r to c } }
            .filter { (r, c) -> mutated[r][c] != LOPSIDED_REGIONS[r][c] }
        assertEquals(1, changed.size)
    }

    @Test
    fun `forceOneSingleCellRegion shrinks the smallest region down to just its solution cell`() {
        val shrunk = requireNotNull(forceOneSingleCellRegion(4, QUADRANT_SOLUTION, QUADRANT_REGIONS, Random(1)))
        assertTrue(isValidAnimalDokuRegionGrid(4, shrunk), "regions are not a valid grid")

        val sizes = regionSizesOf(4, shrunk)
        assertEquals(1, sizes[0])
        assertTrue(sizes.drop(1).all { it > 1 }, "expected every other region to still hold more than one cell: ${sizes.toList()}")

        for (row in 0..3) {
            assertEquals(row, shrunk[row][QUADRANT_SOLUTION[row]])
        }
        assertEquals(0, shrunk[0][QUADRANT_SOLUTION[0]])
    }

    @Test
    fun `forceOneSingleCellRegion never reassigns any regions solution cell`() {
        val shrunk = requireNotNull(forceOneSingleCellRegion(4, QUADRANT_SOLUTION, QUADRANT_REGIONS, Random(1)))
        assertEquals(
            (0..3).toSet(),
            (0..3).map { row -> shrunk[row][QUADRANT_SOLUTION[row]] }.toSet(),
        )
    }

    @Test
    fun `isConnectedWithoutCell rejects a removal that splits its region in two`() {
        val bridgeRegions = listOf(
            listOf(1, 0, 2, 2),
            listOf(1, 0, 0, 0),
            listOf(1, 1, 3, 3),
            listOf(1, 3, 3, 3),
        )
        assertFalse(isConnectedWithoutCell(4, bridgeRegions, region = 0, excluded = 1 to 1))
        assertTrue(isConnectedWithoutCell(4, bridgeRegions, region = 0, excluded = 1 to 3))
    }

}
