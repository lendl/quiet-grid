package com.quietgrid.engine.animaldoku

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val IRREGULAR_REGIONS = listOf(
    listOf(4, 4, 4, 2, 2),
    listOf(4, 4, 2, 2, 2),
    listOf(4, 4, 2, 2, 0),
    listOf(1, 1, 3, 3, 0),
    listOf(1, 1, 1, 0, 0),
)

class AnimalDokuSolverTest {
    @Test
    fun `solveAnimalDoku solves a 5x5 irregular-region puzzle down to completion`() {
        val result = solveAnimalDoku(5, IRREGULAR_REGIONS)
        assertTrue(result.solved, "solver did not finish the irregular board")
    }

    @Test
    fun `solveAnimalDoku fails on a region layout with no valid solution at all`() {
        val impossibleRegions = listOf(
            listOf(0, 1, 2, 2),
            listOf(0, 1, 2, 2),
            listOf(3, 3, 3, 3),
            listOf(3, 3, 3, 3),
        )
        val result = solveAnimalDoku(4, impossibleRegions)
        assertFalse(result.solved, "solver claims to finish a board with no solution")
    }

    @Test
    fun `solveAnimalDoku records each technique it applies on the irregular board in order`() {
        val confinements = listOf(
            AnimalDokuSolveStep(AnimalDokuTechnique.STRUCTURAL_CONFINEMENT, 0),
            AnimalDokuSolveStep(AnimalDokuTechnique.CONFINEMENT, 0),
        )
        val placements = List(5) { AnimalDokuSolveStep(AnimalDokuTechnique.SINGLETON, 0) }
        assertEquals(confinements + placements, solveAnimalDoku(5, IRREGULAR_REGIONS).steps)
    }
}
