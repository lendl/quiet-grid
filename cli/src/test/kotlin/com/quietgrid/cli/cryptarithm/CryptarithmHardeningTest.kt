package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.gradeCryptarithm
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val HARD_SEED = 1L
private const val EXPERT_SEED = 4L
private const val LETTER_CAP_SEED = 1L

class CryptarithmHardeningTest {
    @Test
    fun `a seeded hard puzzle is hard, unique and shaped`() {
        val attempt = attemptCryptarithm(Difficulty.HARD, CRYPTARITHM_LAYOUT_LINES, CryptarithmTierUsage.EMPTY, "t", Random(HARD_SEED))
        val grading = gradeCryptarithm(assertIs<CryptarithmAttempt.Accepted>(attempt).entry)
        assertEquals(1, grading.answers)
        assertEquals("hard", grading.grade)
        assertTrue(grading.shapeOk)
    }

    @Test
    fun `a climb never takes the puzzle past the draft's letter count`() {
        val random = Random(LETTER_CAP_SEED)
        val draft = assertNotNull(buildCryptarithmDraft(Difficulty.HARD, CRYPTARITHM_LAYOUT_LINES, listOf(CryptarithmSeed.UNITS), 5, random))
        val hardened = assertNotNull(hardenCryptarithm(draft, Difficulty.HARD, random))
        assertTrue(hardened.answer.size <= draft.answer.size)
    }

    @Test
    fun `a seeded expert puzzle is expert with a chained trick`() {
        val attempt = attemptCryptarithm(Difficulty.EXPERT, CRYPTARITHM_LAYOUT_LINES, CryptarithmTierUsage.EMPTY, "t", Random(EXPERT_SEED))
        val grading = gradeCryptarithm(assertIs<CryptarithmAttempt.Accepted>(attempt).entry)
        assertEquals(1, grading.answers)
        assertEquals("expert", grading.grade)
        assertTrue(grading.shapeOk)
        assertTrue(grading.profile.chainedTricks >= 1)
    }
}
