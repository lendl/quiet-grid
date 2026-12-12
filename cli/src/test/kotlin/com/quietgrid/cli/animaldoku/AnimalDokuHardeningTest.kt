package com.quietgrid.cli.animaldoku

import com.quietgrid.engine.animaldoku.AnimalDokuSolveResult
import com.quietgrid.engine.animaldoku.AnimalDokuSolveStep
import com.quietgrid.engine.animaldoku.AnimalDokuTechnique
import com.quietgrid.engine.animaldoku.classifyAnimalDokuDifficulty
import com.quietgrid.engine.core.Difficulty
import kotlin.random.Random
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

private class SeededRepair(val size: Int, val solution: IntArray, val repaired: AnimalDokuRepairedPuzzle, val random: Random)

private fun seededRepair(size: Int, seed: Int): SeededRepair {
    val random = Random(seed)
    val solution = requireNotNull(generateSolutionPermutation(size, random = random)) { "seed $seed made no solution" }
    val initialRegions = requireNotNull(growRegions(size, solution, random = random)) { "seed $seed grew no regions" }
    val repaired = requireNotNull(repairRegionsTowardUniqueSolution(size, solution, initialRegions, 400, random = random)) {
        "seed $seed did not repair to one solution"
    }
    return SeededRepair(size, solution, repaired, random)
}

private fun whatIfResult(depth: Int, count: Int = 1): AnimalDokuSolveResult = AnimalDokuSolveResult(
    solved = true,
    steps = List(count) { AnimalDokuSolveStep(AnimalDokuTechnique.CHAIN, depth + 1) } + AnimalDokuSolveStep(AnimalDokuTechnique.SINGLETON, 0),
)

class AnimalDokuHardeningTest {
    @Test
    fun `hardnessKeyOf reflects the tier the deepest what-if and the steps at that tier`() {
        val result = AnimalDokuSolveResult(
            solved = true,
            steps = listOf(
                AnimalDokuSolveStep(AnimalDokuTechnique.CONFINEMENT, 0),
                AnimalDokuSolveStep(AnimalDokuTechnique.CHAIN, 3),
                AnimalDokuSolveStep(AnimalDokuTechnique.CHAIN, 4),
            ),
        )
        assertEquals(HardnessKey(tierRank = 2, maxWhatIfDepth = 3, tierRepeats = 2), hardnessKeyOf(result))
    }

    @Test
    fun `HardnessKey compares by tier first`() {
        val lowerTier = HardnessKey(tierRank = 1, maxWhatIfDepth = 9, tierRepeats = 99)
        val higherTier = HardnessKey(tierRank = 2, maxWhatIfDepth = 0, tierRepeats = 0)
        assertTrue(higherTier > lowerTier)
    }

    @Test
    fun `HardnessKey compares by what-if depth when the tier ties`() {
        val shallower = HardnessKey(tierRank = 2, maxWhatIfDepth = 1, tierRepeats = 9)
        val deeper = HardnessKey(tierRank = 2, maxWhatIfDepth = 3, tierRepeats = 1)
        assertTrue(deeper > shallower)
    }

    @Test
    fun `HardnessKey compares by steps at the tier when tier and depth tie`() {
        val fewer = HardnessKey(tierRank = 2, maxWhatIfDepth = 3, tierRepeats = 2)
        val more = HardnessKey(tierRank = 2, maxWhatIfDepth = 3, tierRepeats = 5)
        assertTrue(more > fewer)
    }

    @Test
    fun `expert has no ceiling so a candidate that already classifies as expert is still acceptable`() {
        val candidateResult = whatIfResult(depth = 5)
        assertEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(candidateResult))
        val best = HardnessKey(tierRank = 2, maxWhatIfDepth = 0, tierRepeats = 1)
        assertTrue(isAcceptableHardeningCandidate(10, candidateResult, hardnessKeyOf(candidateResult), best, Difficulty.EXPERT))
    }

    @Test
    fun `hard rejects a candidate that would already classify as expert`() {
        val candidateResult = whatIfResult(depth = 4)
        assertEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(candidateResult))
        val best = HardnessKey(tierRank = 2, maxWhatIfDepth = 0, tierRepeats = 1)
        assertFalse(isAcceptableHardeningCandidate(9, candidateResult, hardnessKeyOf(candidateResult), best, Difficulty.HARD))
    }

    @Test
    fun `hard accepts a candidate with a shallow what-if that still classifies as hard`() {
        val candidateResult = whatIfResult(depth = 2, count = 3)
        assertEquals(Difficulty.HARD, classifyAnimalDokuDifficulty(candidateResult))
        val best = HardnessKey(tierRank = 2, maxWhatIfDepth = 0, tierRepeats = 1)
        assertTrue(isAcceptableHardeningCandidate(8, candidateResult, hardnessKeyOf(candidateResult), best, Difficulty.HARD))
    }

    @Test
    fun `a candidate that would score lower than the current best is rejected regardless of tier`() {
        val worseResult = AnimalDokuSolveResult(solved = true, steps = listOf(AnimalDokuSolveStep(AnimalDokuTechnique.PAIRING_2, 0)))
        val best = HardnessKey(tierRank = 2, maxWhatIfDepth = 0, tierRepeats = 4)
        val worse = hardnessKeyOf(worseResult)
        assertFalse(isAcceptableHardeningCandidate(8, worseResult, worse, best, Difficulty.HARD))
        assertFalse(isAcceptableHardeningCandidate(8, worseResult, worse, best, Difficulty.EXPERT))
    }

    @Test
    fun `an equal candidate counts as acceptable a plateau not a regression`() {
        val sameResult = AnimalDokuSolveResult(solved = true, steps = List(4) { AnimalDokuSolveStep(AnimalDokuTechnique.PAIRING_3, 0) })
        val best = hardnessKeyOf(sameResult)
        assertTrue(isAcceptableHardeningCandidate(8, sameResult, best, best, Difficulty.HARD))
    }

    @Test
    fun `hardenTowardDifficulty never returns a puzzle easier than the one it started with`() {
        val start = seededRepair(6, seed = 2)
        val initialKey = hardnessKeyOf(start.repaired.solveResult)

        val hardened = hardenTowardDifficulty(
            6, start.solution, start.repaired.regions, start.repaired.solveResult, Difficulty.HARD,
            maxStallMutations = 500, random = start.random,
        )

        val hardenedKey = hardnessKeyOf(hardened.solveResult)
        assertTrue(hardenedKey >= initialKey, "hardened $hardenedKey is easier than the start $initialKey")
        assertTrue(hardened.solveResult.solved, "hardened layout does not solve")
    }

    @Test
    fun `hardenTowardDifficulty for hard never lets the result classify as expert`() {
        val start = seededRepair(9, seed = 2)
        assertNotEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(start.repaired.solveResult))

        val hardened = hardenTowardDifficulty(
            9, start.solution, start.repaired.regions, start.repaired.solveResult, Difficulty.HARD,
            maxStallMutations = 300, random = start.random,
        )

        assertNotEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(hardened.solveResult))
    }

    @Test
    fun `hardenTowardDifficulty leaves a puzzle that already reaches the target tier alone`() {
        val start = seededRepair(6, seed = 2)
        assertEquals(Difficulty.EASY, classifyAnimalDokuDifficulty(start.repaired.solveResult))

        val hardened = hardenTowardDifficulty(
            6, start.solution, start.repaired.regions, start.repaired.solveResult, Difficulty.EASY,
            maxStallMutations = 500, random = start.random,
        )

        assertEquals(start.repaired.regions, hardened.regions)
    }
}
