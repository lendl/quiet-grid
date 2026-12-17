package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

internal val mediumExample = linesEntry(
    "CD + DC = FF",
    "F * C = KH",
    givens = mapOf("C" to 3),
    solution = mapOf("C" to 3, "D" to 4, "F" to 7, "H" to 1, "K" to 2),
)

class CryptarithmTransformTest {
    private fun letterSet(entry: CryptarithmPuzzleEntry) = entry.toPuzzle().letters.toSet()

    @Test
    fun `a form renames letters and keeps the key`() {
        val form = cryptarithmForm(mediumExample, 3)
        assertNotEquals(letterSet(mediumExample), letterSet(form))
        assertEquals(cryptarithmDedupKey(mediumExample), cryptarithmDedupKey(form))
    }

    @Test
    fun `a form's solution still solves it`() {
        val form = cryptarithmForm(mediumExample, 3)
        assertTrue(isCryptarithmSolved(form.toPuzzle(), form.solution.toCharDigits()))
    }

    @Test
    fun `form zero is the entry itself`() {
        assertEquals(mediumExample, cryptarithmForm(mediumExample, 0))
    }

    @Test
    fun `odd forms transpose grids`() {
        val back = transposeCryptarithmGrid(cryptarithmForm(gridEntry(sampleGrid), 1).grid)
        val renaming = sampleGrid.flatten().zip(back.flatten()).flatMap { (from, to) -> from.toList().zip(to.toList()) }.toMap()
        assertEquals(sampleGrid.map { row -> row.map { token -> token.map { renaming.getValue(it) }.joinToString("") } }, back)
    }
}
