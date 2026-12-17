package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CryptarithmFreeChoiceTest {
    private val two = mapOf('C' to 2)

    @Test
    fun `every open digit leading to an answer holds`() {
        val state = stateOf(listOf("C + D = F"), two, mapOf('D' to setOf(1, 3), 'F' to setOf(3, 5)))
        assertTrue(cryptarithmFreeChoiceHolds(state.puzzle, state))
    }

    @Test
    fun `one dead digit breaks it`() {
        val state = stateOf(listOf("C + D = F"), two, mapOf('D' to setOf(1, 3, 8), 'F' to setOf(3, 5)))
        assertFalse(cryptarithmFreeChoiceHolds(state.puzzle, state))
    }

    @Test
    fun `a loose sum solves with one free choice`() {
        val result = solveCryptarithm(puzzleOf(listOf("C + D = F"), two), allowFreeChoice = true)
        assertTrue(result.solved)
        assertEquals(1, result.freeChoices)
        assertEquals(
            listOf(
                CryptarithmTechnique.SIZE_CHECK,
                CryptarithmTechnique.CASE_CHECK,
                CryptarithmTechnique.FREE_CHOICE,
                CryptarithmTechnique.WORK_IT_OUT,
            ),
            result.steps.map { it.technique },
        )
    }
}
