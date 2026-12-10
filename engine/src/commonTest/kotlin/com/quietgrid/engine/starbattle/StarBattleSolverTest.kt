package com.quietgrid.engine.starbattle

import kotlin.test.assertTrue
import kotlin.test.Test

class StarBattleSolverTest {
    @Test
    fun `solves a trivial k=1 5x5 puzzle by forced placement and confinement alone`() {
        val regions = listOf(
            listOf(4, 1, 1, 2, 2),
            listOf(4, 1, 1, 0, 0),
            listOf(3, 3, 1, 0, 0),
            listOf(3, 3, 3, 0, 0),
            listOf(3, 3, 3, 0, 0),
        )
        val result = solveStarBattle(5, 1, regions)
        assertTrue(result.solved)
        assertTrue(result.steps.none { it.technique == StarBattleTechnique.CHAIN })
    }

    @Test
    fun `a touch step resolves a puzzle forced placement confinement and pairing alone cannot`() {
        val regions = listOf(
            listOf(3, 3, 3, 3, 0),
            listOf(3, 4, 4, 4, 0),
            listOf(3, 4, 4, 4, 0),
            listOf(3, 1, 2, 0, 0),
            listOf(1, 1, 2, 0, 0),
        )
        val result = solveStarBattle(5, 1, regions)
        assertTrue(result.solved)
        assertTrue(result.steps.any { it.technique == StarBattleTechnique.TOUCH })
        assertTrue(result.steps.none { it.technique == StarBattleTechnique.CHAIN })
    }

    @Test
    fun `chain contradiction resolves a puzzle that touch steps alone cannot`() {
        val regions = listOf(
            listOf(1, 1, 1, 0, 0, 2, 2, 2),
            listOf(1, 1, 1, 0, 2, 2, 2, 4),
            listOf(5, 1, 3, 2, 2, 4, 4, 4),
            listOf(5, 1, 3, 3, 4, 4, 4, 7),
            listOf(5, 4, 4, 4, 4, 6, 4, 7),
            listOf(5, 4, 5, 5, 4, 6, 7, 7),
            listOf(5, 5, 5, 5, 5, 6, 7, 7),
            listOf(5, 5, 5, 5, 5, 7, 7, 7),
        )
        val result = solveStarBattle(8, 1, regions)
        assertTrue(result.solved)
        assertTrue(result.steps.any { it.technique == StarBattleTechnique.CHAIN })
    }
}
