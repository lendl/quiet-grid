package com.quietgrid.engine.animaldoku

import com.quietgrid.engine.core.Difficulty
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun solved(vararg steps: AnimalDokuSolveStep): AnimalDokuSolveResult =
    AnimalDokuSolveResult(solved = true, steps = listOf(AnimalDokuSolveStep(AnimalDokuTechnique.CONFINEMENT, 0)) + steps + AnimalDokuSolveStep(AnimalDokuTechnique.SINGLETON, 0))

private fun whatIf(depth: Int) = AnimalDokuSolveStep(AnimalDokuTechnique.CHAIN, depth + 1)

class AnimalDokuDifficultyTest {
    @Test
    fun `an unsolved result gets no tier`() {
        assertNull(classifyAnimalDokuDifficulty(AnimalDokuSolveResult(solved = false, steps = emptyList())))
    }

    @Test
    fun `singles and confinement alone are easy`() {
        assertEquals(Difficulty.EASY, classifyAnimalDokuDifficulty(solved()))
    }

    @Test
    fun `a cover check is easy`() {
        assertEquals(Difficulty.EASY, classifyAnimalDokuDifficulty(solved(whatIf(0), whatIf(0))))
    }

    @Test
    fun `pairing two units is medium`() {
        assertEquals(Difficulty.MEDIUM, classifyAnimalDokuDifficulty(solved(AnimalDokuSolveStep(AnimalDokuTechnique.PAIRING_2, 0))))
    }

    @Test
    fun `pairing three units is hard`() {
        assertEquals(Difficulty.HARD, classifyAnimalDokuDifficulty(solved(AnimalDokuSolveStep(AnimalDokuTechnique.PAIRING_3, 0))))
    }

    @Test
    fun `a what-if of depth three is hard`() {
        assertEquals(Difficulty.HARD, classifyAnimalDokuDifficulty(solved(whatIf(3))))
    }

    @Test
    fun `a what-if of depth four is expert`() {
        assertEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(solved(whatIf(4))))
    }

    @Test
    fun `pairing four units is expert`() {
        assertEquals(Difficulty.EXPERT, classifyAnimalDokuDifficulty(solved(AnimalDokuSolveStep(AnimalDokuTechnique.PAIRING_4_PLUS, 0))))
    }

    @Test
    fun `many shallow what-ifs stay hard`() {
        val steps = List(20) { whatIf(2) }.toTypedArray()
        assertEquals(Difficulty.HARD, classifyAnimalDokuDifficulty(solved(*steps)))
    }

    @Test
    fun `analyzeSolveResult reports the deepest what-if and the steps of each tier`() {
        val profile = analyzeSolveResult(solved(whatIf(0), AnimalDokuSolveStep(AnimalDokuTechnique.PAIRING_2, 0), whatIf(2), whatIf(5)))
        assertEquals(3, profile.tierRank)
        assertEquals(5, profile.maxWhatIfDepth)
        assertEquals(1, profile.expertRepeats)
        assertEquals(1, profile.hardRepeats)
        assertEquals(1, profile.mediumRepeats)
        assertEquals(1, profile.coverRepeats)
        assertEquals(5, profile.stepsBeforeFirstPlacement)
    }

    private fun regionsWithSizes(size: Int, sizes: List<Int>): List<List<Int>> {
        val flat = sizes.flatMapIndexed { region, count -> List(count) { region } }
        return flat.chunked(size)
    }

    @Test
    fun `hard rejects a region smaller than three cells`() {
        assertFalse(meetsAnimalDokuRegionShape(Difficulty.HARD, 8, regionsWithSizes(8, listOf(2, 10, 8, 8, 8, 8, 10, 10))))
        assertTrue(meetsAnimalDokuRegionShape(Difficulty.HARD, 8, regionsWithSizes(8, listOf(3, 9, 8, 8, 8, 8, 10, 10))))
    }

    @Test
    fun `expert needs every region at least four cells and one covering a quarter of the grid`() {
        assertTrue(meetsAnimalDokuRegionShape(Difficulty.EXPERT, 10, regionsWithSizes(10, listOf(4, 25, 8, 8, 8, 8, 9, 10, 10, 10))))
        assertFalse(meetsAnimalDokuRegionShape(Difficulty.EXPERT, 10, regionsWithSizes(10, listOf(3, 26, 8, 8, 8, 8, 9, 10, 10, 10))))
        assertFalse(meetsAnimalDokuRegionShape(Difficulty.EXPERT, 10, regionsWithSizes(10, listOf(10, 10, 10, 10, 10, 10, 10, 10, 10, 10))))
    }

    @Test
    fun `classifyAnimalDokuPuzzle drops a puzzle whose regions miss its tiers shape`() {
        val result = solved(AnimalDokuSolveStep(AnimalDokuTechnique.PAIRING_4_PLUS, 0))
        val flat = regionsWithSizes(10, List(10) { 10 })
        val shaped = regionsWithSizes(10, listOf(4, 25, 8, 8, 8, 8, 9, 10, 10, 10))
        assertNull(classifyAnimalDokuPuzzle(10, flat, result))
        assertEquals(Difficulty.EXPERT, classifyAnimalDokuPuzzle(10, shaped, result))
    }
}
