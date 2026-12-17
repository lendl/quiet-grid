package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

internal fun linesEntry(vararg lines: String, givens: Map<String, Int> = emptyMap(), solution: Map<String, Int> = emptyMap()) =
    CryptarithmPuzzleEntry(id = "t", difficulty = "medium", layout = CRYPTARITHM_LAYOUT_LINES, lines = lines.toList(), givens = givens, solution = solution)

internal val sampleGrid = listOf(
    listOf("C", "+", "D", "=", "F"),
    listOf("*", "", "-", "", "-"),
    listOf("H", "-", "K", "=", "L"),
    listOf("=", "", "=", "", "="),
    listOf("M", "", "N", "", "P"),
)

internal fun gridEntry(grid: List<List<String>>) =
    CryptarithmPuzzleEntry(id = "g", difficulty = "medium", layout = CRYPTARITHM_LAYOUT_GRID, grid = grid, solution = emptyMap())

class CryptarithmCanonicalTest {
    private fun key(vararg lines: String) = cryptarithmDedupKey(linesEntry(*lines))

    @Test
    fun `renamed letters give the same key`() {
        assertEquals(key("CD + DC = FF"), key("HK + KH = LL"))
    }

    @Test
    fun `swapped sides give the same key`() {
        assertEquals(key("CD + DC = FF"), key("FF = CD + DC"))
    }

    @Test
    fun `swapped sum operands give the same key`() {
        assertEquals(key("CD + DC = FF"), key("DC + CD = FF"))
    }

    @Test
    fun `swapped product operands give the same key`() {
        assertEquals(key("F * C = KH"), key("C * F = KH"))
    }

    @Test
    fun `line order does not change the key`() {
        assertEquals(key("CD + DC = FF", "F * C = KH"), key("F * C = KH", "CD + DC = FF"))
    }

    @Test
    fun `a different pattern gives a different key`() {
        assertNotEquals(key("CD + DC = FF"), key("CD + CD = FF"))
    }

    @Test
    fun `givens do not change the key`() {
        assertEquals(key("CD + DC = FF"), cryptarithmDedupKey(linesEntry("CD + DC = FF", givens = mapOf("C" to 3))))
    }

    @Test
    fun `a transposed grid gives the same key`() {
        assertEquals(cryptarithmDedupKey(gridEntry(sampleGrid)), cryptarithmDedupKey(gridEntry(transposeCryptarithmGrid(sampleGrid))))
    }
}
