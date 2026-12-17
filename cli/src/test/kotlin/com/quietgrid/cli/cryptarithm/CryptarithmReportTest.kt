package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val SQUARES_ENTRY = CryptarithmPuzzleEntry(
    id = "m",
    difficulty = "medium",
    layout = CRYPTARITHM_LAYOUT_LINES,
    lines = listOf("Y * Y = NY", "F * P + Y = YF", "YN + Y = YF"),
    givens = mapOf("P" to 7),
    solution = mapOf("Y" to 6, "N" to 3, "F" to 9, "P" to 7),
)

private fun squaresTier(count: Int): List<CryptarithmPuzzleEntry> = List(count) { SQUARES_ENTRY.copy(id = "m$it") }

class CryptarithmReportTest {
    @Test
    fun `a trick type above thirty percent is reported`() {
        val problems = cryptarithmVarietyProblems("medium", cryptarithmTierReport(squaresTier(50)), 4..4)
        assertTrue(problems.any { "SQUARES" in it })
    }

    @Test
    fun `a tier under fifty puzzles reports nothing`() {
        assertEquals(emptyList(), cryptarithmVarietyProblems("medium", cryptarithmTierReport(squaresTier(49)), 4..7))
    }

    @Test
    fun `a missing letter count is reported`() {
        val problems = cryptarithmVarietyProblems("medium", cryptarithmTierReport(squaresTier(50)), 4..7)
        assertTrue(problems.any { it.startsWith("letters 7 ") })
    }
}
