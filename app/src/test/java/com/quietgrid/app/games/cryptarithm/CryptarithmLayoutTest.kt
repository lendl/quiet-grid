package com.quietgrid.app.games.cryptarithm

import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun linesEntry(vararg lines: String) = CryptarithmPuzzleEntry(
    id = "cryptarithm-layout-test",
    difficulty = "expert",
    layout = "lines",
    lines = lines.toList(),
    solution = emptyMap(),
)

private fun CryptarithmGlyphGrid.at(row: Int, col: Int): CryptarithmGlyph? =
    glyphs.firstOrNull { it.row == row && it.col == col }

class CryptarithmLayoutTest {

    @Test
    fun `a sum is stacked with the result under the line`() {
        val grid = cryptarithmGlyphGrid(linesEntry("CD + DC = FF"))

        assertEquals(3, grid.columns)
        assertEquals(3, grid.rows)
        assertEquals('+', grid.at(1, 0)?.char)
        assertEquals(listOf('C', 'D'), listOf(grid.at(0, 1)?.char, grid.at(0, 2)?.char))
        assertEquals(listOf('D', 'C'), listOf(grid.at(1, 1)?.char, grid.at(1, 2)?.char))
        assertEquals(listOf('F', 'F'), listOf(grid.at(2, 1)?.char, grid.at(2, 2)?.char))
        assertEquals(listOf(CryptarithmBar(row = 1, fromCol = 0, toCol = 2, equationIndex = 0, over = false)), grid.bars)
    }

    @Test
    fun `a product stays on one row`() {
        val grid = cryptarithmGlyphGrid(linesEntry("F * C = KH"))

        assertEquals(1, grid.rows)
        assertEquals(6, grid.columns)
        assertEquals(listOf('F', '×', 'C', '=', 'K', 'H'), grid.glyphs.sortedBy { it.col }.map { it.char })
    }

    @Test
    fun `brackets appear only when needed`() {
        val bracketed = cryptarithmGlyphGrid(linesEntry("(C + D) * F = HK"))
        val plain = cryptarithmGlyphGrid(linesEntry("C + D * F = HK"))

        assertEquals(2, bracketed.glyphs.count { it.kind == CryptarithmGlyphKind.BRACKET })
        assertEquals(0, plain.glyphs.count { it.kind == CryptarithmGlyphKind.BRACKET })
    }

    @Test
    fun `the exponent is a superscript`() {
        val grid = cryptarithmGlyphGrid(linesEntry("F ^ C = KH"))

        assertEquals(listOf('C'), grid.glyphs.filter { it.superscript }.map { it.char })
    }

    @Test
    fun `several lines are stacked with a blank row and centered`() {
        val grid = cryptarithmGlyphGrid(linesEntry("C + D = F", "F * C = KH"))

        assertEquals(5, grid.rows)
        assertEquals(6, grid.columns)
        assertEquals('C', grid.at(0, 3)?.char)
        assertEquals(1, grid.at(4, 0)?.equationIndex)
    }

    @Test
    fun `the widest expert line fits a compact board`() {
        val grid = cryptarithmGlyphGrid(linesEntry("(CDF + HKL) * M ^ N = PRTV"))

        val size = cryptarithmGlyphSize(grid, 320f, 300f)

        assertTrue(size * grid.columns <= 320f)
        assertTrue(size > 0f)
    }

    @Test
    fun `a three by three grid fits a compact board`() {
        val entry = CryptarithmPuzzleEntry(
            id = "cryptarithm-layout-grid",
            difficulty = "expert",
            layout = "grid",
            grid = listOf(
                listOf("CDF", "+", "HKL", "-", "MNP", "=", "RTV"),
                listOf("+", "", "-", "", "+", "", "+"),
                listOf("WYC", "-", "DFH", "+", "KLM", "=", "NPR"),
                listOf("-", "", "+", "", "-", "", "-"),
                listOf("TVW", "+", "YCD", "-", "FHK", "=", "LMN"),
                listOf("=", "", "=", "", "=", "", "="),
                listOf("PRT", "", "VWY", "", "CDF", "", "HKL"),
            ),
            solution = emptyMap(),
        )
        val grid = cryptarithmGlyphGrid(entry)

        val size = cryptarithmGlyphSize(grid, 320f, 300f)

        assertEquals(15, grid.columns)
        assertTrue(size * grid.columns <= 320f)
        assertTrue(size > 0f)
    }
}
