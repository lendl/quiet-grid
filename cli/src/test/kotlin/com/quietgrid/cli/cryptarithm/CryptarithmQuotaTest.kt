package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CryptarithmTechnique
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CryptarithmQuotaTest {
    private val usage = CryptarithmTierUsage(
        trickCounts = mapOf(CryptarithmTechnique.SQUARES to 15),
        letterCounts = emptyMap(),
        layouts = mapOf(CRYPTARITHM_LAYOUT_LINES to 40),
        total = 40,
        trickFree = 10,
    )

    @Test
    fun `a trick already at thirty percent of the run's tier is refused`() {
        val reason = cryptarithmQuotaReason(Difficulty.MEDIUM, usage, setOf(CryptarithmTechnique.SQUARES), finalTotal = 50)
        assertEquals("quota SQUARES", reason)
    }

    @Test
    fun `a trick-free medium puzzle past twenty percent is refused`() {
        assertEquals("quota trick-free", cryptarithmQuotaReason(Difficulty.MEDIUM, usage, emptySet(), finalTotal = 50))
    }

    @Test
    fun `a trick under its share is allowed`() {
        assertNull(cryptarithmQuotaReason(Difficulty.MEDIUM, usage, setOf(CryptarithmTechnique.REVERSAL), finalTotal = 50))
    }

    @Test
    fun `a trick-free easy puzzle is allowed`() {
        assertNull(cryptarithmQuotaReason(Difficulty.EASY, usage.copy(trickCounts = emptyMap(), trickFree = 40), emptySet(), finalTotal = 50))
    }
}
