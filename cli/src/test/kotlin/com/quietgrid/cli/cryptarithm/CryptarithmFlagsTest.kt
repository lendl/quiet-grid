package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CryptarithmFlagsTest {
    @Test
    fun `expert grids never fit challenger`() {
        val entry = CryptarithmPuzzleEntry(
            id = "x",
            difficulty = "expert",
            layout = CRYPTARITHM_LAYOUT_GRID,
            grid = listOf(
                listOf("VF", "*", "FD", "-", "C", "=", "TN"),
                listOf("+", "", "-", "", "*", "", "+"),
                listOf("F", "+", "WV", "+", "FF", "=", "HFJ"),
                listOf("+", "", "+", "", "*", "", "-"),
                listOf("FN", "*", "C", "/", "T", "=", "C"),
                listOf("=", "", "=", "", "=", "", "="),
                listOf("HNT", "", "HJ", "", "CJ", "", "WD"),
            ),
            solution = mapOf("V" to 4, "F" to 9, "D" to 6, "C" to 8, "T" to 3, "N" to 5, "W" to 7, "H" to 1, "J" to 2),
        )
        assertFalse(cryptarithmChallengerFit(entry))
    }

    @Test
    fun `medium two by two grids fit challenger`() {
        val entry = CryptarithmPuzzleEntry(
            id = "m",
            difficulty = "medium",
            layout = CRYPTARITHM_LAYOUT_GRID,
            grid = listOf(
                listOf("WW", "-", "V", "=", "L"),
                listOf("+", "", "+", "", "+"),
                listOf("W", "+", "VJ", "=", "VC"),
                listOf("=", "", "=", "", "="),
                listOf("WV", "", "VF", "", "JJ"),
            ),
            givens = mapOf("J" to 3),
            solution = mapOf("W" to 1, "V" to 2, "J" to 3, "L" to 9, "C" to 4, "F" to 5),
        )
        assertTrue(cryptarithmChallengerFit(entry))
    }
}
