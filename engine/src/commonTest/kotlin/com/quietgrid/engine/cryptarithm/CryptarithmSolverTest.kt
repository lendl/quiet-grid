package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CryptarithmSolverTest {
    @Test
    fun `an easy puzzle solves with three work outs`() {
        val result = solveCryptarithm(puzzleOf(listOf("C + D = FH", "H + C = K", "K - D = L"), mapOf('C' to 7, 'D' to 5)))
        assertTrue(result.solved)
        assertEquals(List(3) { CryptarithmTechnique.WORK_IT_OUT }, result.steps.map { it.technique })
    }

    @Test
    fun `the solver stops at max tier`() {
        val result = solveCryptarithm(puzzleOf(listOf("CD + DC = FF"), mapOf('F' to 7)), maxTier = 0)
        assertFalse(result.solved)
        assertEquals(listOf(CryptarithmTechnique.COLUMN_CHECK), result.steps.map { it.technique })
    }
}
