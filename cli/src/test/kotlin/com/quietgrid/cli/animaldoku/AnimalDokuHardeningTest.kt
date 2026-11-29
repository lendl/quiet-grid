package com.quietgrid.cli.animaldoku

import com.quietgrid.engine.animaldoku.AnimalDokuSolveResult
import com.quietgrid.engine.animaldoku.AnimalDokuSolveStep
import com.quietgrid.engine.animaldoku.AnimalDokuTechnique
import com.quietgrid.engine.animaldoku.classifyAnimalDokuDifficulty
import com.quietgrid.engine.core.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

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

private fun chainResult(chains: Int, depth: Int, stepsBeforeFirstPlacement: Int): AnimalDokuSolveResult {
    val steps = mutableListOf<AnimalDokuSolveStep>()
    repeat(stepsBeforeFirstPlacement) { steps.add(AnimalDokuSolveStep(AnimalDokuTechnique.CHAIN, depth)) }
    steps.add(AnimalDokuSolveStep(AnimalDokuTechnique.SINGLETON, 0))
    repeat(chains - stepsBeforeFirstPlacement) { steps.add(AnimalDokuSolveStep(AnimalDokuTechnique.CHAIN, depth)) }
    repeat(5) { steps.add(AnimalDokuSolveStep(AnimalDokuTechnique.SINGLETON, 0)) }
    return AnimalDokuSolveResult(solved = true, steps = steps)
}

class AnimalDokuHardeningTest {
    @Test
    fun `hardnessKeyOf reflects hardest technique its repeat count and max chain depth`() {
        val result = AnimalDokuSolveResult(
            solved = true,
            steps = listOf(
                AnimalDokuSolveStep(AnimalDokuTechnique.CONFINEMENT, 0),
                AnimalDokuSolveStep(AnimalDokuTechnique.CHAIN, 4),
                AnimalDokuSolveStep(AnimalDokuTechnique.CHAIN, 6),
            ),
        )
        val key = hardnessKeyOf(result)
        assertEquals(AnimalDokuTechnique.CHAIN.ordinal, key.hardestTechniqueOrdinal)
        assertEquals(2, key.hardestTechniqueRepeatCount)
        assertEquals(6, key.maxChainDepth)
    }

    @Test
    fun `HardnessKey compares lexicographically by technique ordinal first`() {
        val weakerTechnique = HardnessKey(hardestTechniqueOrdinal = 1, hardestTechniqueRepeatCount = 99, maxChainDepth = 99)
        val strongerTechnique = HardnessKey(hardestTechniqueOrdinal = 2, hardestTechniqueRepeatCount = 0, maxChainDepth = 0)
        assertTrue(strongerTechnique > weakerTechnique)
    }

    @Test
    fun `HardnessKey compares by repeat count when technique ordinal ties`() {
        val fewerRepeats = HardnessKey(hardestTechniqueOrdinal = 3, hardestTechniqueRepeatCount = 2, maxChainDepth = 0)
        val moreRepeats = HardnessKey(hardestTechniqueOrdinal = 3, hardestTechniqueRepeatCount = 5, maxChainDepth = 0)
        assertTrue(moreRepeats > fewerRepeats)
    }

    @Test
    fun `HardnessKey compares by chain depth when technique and repeat count tie`() {
        val shallower = HardnessKey(hardestTechniqueOrdinal = 5, hardestTechniqueRepeatCount = 2, maxChainDepth = 3)
        val deeper = HardnessKey(hardestTechniqueOrdinal = 5, hardestTechniqueRepeatCount = 2, maxChainDepth = 6)
        assertTrue(deeper > shallower)
    }

    @Test
    fun `expert has no ceiling so a candidate that already classifies as expert is still acceptable`() {
        val size = 10
        val candidateResult = chainResult(chains = 10, depth = 6, stepsBeforeFirstPlacement = 8)
        assertEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(size, candidateResult))
        val best = HardnessKey(hardestTechniqueOrdinal = AnimalDokuTechnique.PAIRING_3.ordinal, hardestTechniqueRepeatCount = 1, maxChainDepth = 0)
        val candidate = hardnessKeyOf(candidateResult)
        assertTrue(isAcceptableHardeningCandidate(size, candidateResult, candidate, best, Difficulty.EXPERT))
    }

    @Test
    fun `hard rejects a candidate that would already classify as expert`() {
        val size = 9
        val candidateResult = chainResult(chains = 10, depth = 6, stepsBeforeFirstPlacement = 8)
        assertEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(size, candidateResult))
        val best = HardnessKey(hardestTechniqueOrdinal = AnimalDokuTechnique.PAIRING_3.ordinal, hardestTechniqueRepeatCount = 1, maxChainDepth = 0)
        val candidate = hardnessKeyOf(candidateResult)
        assertFalse(isAcceptableHardeningCandidate(size, candidateResult, candidate, best, Difficulty.HARD))
    }

    @Test
    fun `hard accepts a candidate with a shallow chain that still classifies as hard`() {
        val size = 8
        val candidateResult = chainResult(chains = 3, depth = 3, stepsBeforeFirstPlacement = 3)
        assertEquals(Difficulty.HARD, classifyAnimalDokuDifficulty(size, candidateResult))
        val best = HardnessKey(hardestTechniqueOrdinal = AnimalDokuTechnique.PAIRING_3.ordinal, hardestTechniqueRepeatCount = 1, maxChainDepth = 0)
        val candidate = hardnessKeyOf(candidateResult)
        assertTrue(isAcceptableHardeningCandidate(size, candidateResult, candidate, best, Difficulty.HARD))
    }

    @Test
    fun `a candidate that would score lower than the current best is rejected regardless of tier`() {
        val size = 8
        val worseResult = AnimalDokuSolveResult(
            solved = true,
            steps = listOf(AnimalDokuSolveStep(AnimalDokuTechnique.PAIRING_2, 0)),
        )
        val best = HardnessKey(hardestTechniqueOrdinal = AnimalDokuTechnique.PAIRING_3.ordinal, hardestTechniqueRepeatCount = 4, maxChainDepth = 0)
        val worse = hardnessKeyOf(worseResult)
        assertFalse(isAcceptableHardeningCandidate(size, worseResult, worse, best, Difficulty.HARD))
        assertFalse(isAcceptableHardeningCandidate(size, worseResult, worse, best, Difficulty.EXPERT))
    }

    @Test
    fun `an equal candidate counts as acceptable a plateau not a regression`() {
        val size = 8
        val sameResult = AnimalDokuSolveResult(
            solved = true,
            steps = List(4) { AnimalDokuSolveStep(AnimalDokuTechnique.PAIRING_3, 0) },
        )
        val best = hardnessKeyOf(sameResult)
        assertTrue(isAcceptableHardeningCandidate(size, sameResult, best, best, Difficulty.HARD))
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
        assertTrue("hardened $hardenedKey is easier than the start $initialKey", hardenedKey >= initialKey)
        assertTrue("hardened layout does not solve", hardened.solveResult.solved)
    }

    @Test
    fun `hardenTowardDifficulty for hard never lets the result classify as expert`() {
        val start = seededRepair(9, seed = 2)
        assertNotEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(9, start.repaired.solveResult))

        val hardened = hardenTowardDifficulty(
            9, start.solution, start.repaired.regions, start.repaired.solveResult, Difficulty.HARD,
            maxStallMutations = 300, random = start.random,
        )

        assertNotEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(9, hardened.solveResult))
    }

    @Test
    fun `hardenTowardDifficulty leaves a puzzle that already reaches the target tier alone`() {
        val start = seededRepair(6, seed = 2)
        assertEquals(Difficulty.MEDIUM, classifyAnimalDokuDifficulty(6, start.repaired.solveResult))

        val hardened = hardenTowardDifficulty(
            6, start.solution, start.repaired.regions, start.repaired.solveResult, Difficulty.MEDIUM,
            maxStallMutations = 500, random = start.random,
        )

        assertEquals(start.repaired.regions, hardened.regions)
    }
}
