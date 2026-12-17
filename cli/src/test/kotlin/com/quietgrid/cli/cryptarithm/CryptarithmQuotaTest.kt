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
    fun `a tier under fifty puzzles is capped as if it held fifty`() {
        val reason = cryptarithmQuotaReason(Difficulty.MEDIUM, usage, setOf(CryptarithmTechnique.SQUARES))
        assertEquals("quota SQUARES", reason)
    }

    @Test
    fun `a trick at thirty percent of the current tier is refused`() {
        val grown = usage.copy(trickCounts = mapOf(CryptarithmTechnique.SQUARES to 30), total = 100, trickFree = 20)
        assertEquals("quota SQUARES", cryptarithmQuotaReason(Difficulty.HARD, grown, setOf(CryptarithmTechnique.SQUARES)))
    }

    @Test
    fun `a trick-free medium puzzle past twenty percent is refused`() {
        assertEquals("quota trick-free", cryptarithmQuotaReason(Difficulty.MEDIUM, usage, emptySet()))
    }

    @Test
    fun `a trick under its share is allowed`() {
        assertNull(cryptarithmQuotaReason(Difficulty.MEDIUM, usage, setOf(CryptarithmTechnique.REVERSAL)))
    }

    @Test
    fun `a trick-free easy puzzle is allowed`() {
        assertNull(cryptarithmQuotaReason(Difficulty.EASY, usage.copy(trickCounts = emptyMap(), trickFree = 40), emptySet()))
    }
}
