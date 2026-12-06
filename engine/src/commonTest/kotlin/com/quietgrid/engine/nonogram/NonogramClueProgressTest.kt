package com.quietgrid.engine.nonogram

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NonogramClueProgressTest {
    private val o: NonogramCellValue = null

    @Test
    fun `a fully solved line marks every clue`() {
        assertEquals(listOf(true, true), nonogramClueProgress(listOf(1, 1, 1, 0, 1, 0), listOf(3, 1)))
    }

    @Test
    fun `a block pinned by the edge and a cross is marked`() {
        assertEquals(listOf(true, false), nonogramClueProgress(listOf(1, 1, 0, o, o, o, o, o, o, o), listOf(2, 2)))
    }

    @Test
    fun `a filled block that could still be either clue is not marked`() {
        assertEquals(listOf(false, false), nonogramClueProgress(listOf(o, o, o, 1, 1, 0, o, o, o, o), listOf(2, 2)))
    }

    @Test
    fun `of three equal clues only the pinned first one is marked`() {
        val line = listOf(1, 1, 0, o, o, o, 1, 1, o, o, o, o)
        assertEquals(listOf(true, false, false), nonogramClueProgress(line, listOf(2, 2, 2)))
    }

    @Test
    fun `a line that contradicts its clue returns null`() {
        assertNull(nonogramClueProgress(listOf(1, 0, 1, o), listOf(1)))
    }

    @Test
    fun `a zero clue is marked once every cell is crossed`() {
        assertEquals(listOf(true), nonogramClueProgress(listOf(0, 0, 0), listOf(0)))
    }

    @Test
    fun `a zero clue stays unmarked while a cell is open`() {
        assertEquals(listOf(false), nonogramClueProgress(listOf(0, o, 0), listOf(0)))
    }

    @Test
    fun `a line with more filled cells than its clue reports too many filled`() {
        assertEquals(NonogramLineConflict.TOO_MANY_FILLED, nonogramLineConflict(listOf(1, 0, 1, 0, 1), listOf(1, 1)))
    }

    @Test
    fun `a filled run longer than every clue reports a block too long`() {
        assertEquals(NonogramLineConflict.BLOCK_TOO_LONG, nonogramLineConflict(listOf(1, 1, 1, o, o), listOf(2, 1)))
    }

    @Test
    fun `blocks that cannot fit between crosses report no fit`() {
        assertEquals(NonogramLineConflict.NO_FIT, nonogramLineConflict(listOf(o, o, 0, o, o), listOf(3)))
    }

    @Test
    fun `a line that still fits has no conflict`() {
        assertNull(nonogramLineConflict(listOf(1, o, o, o), listOf(2)))
    }
}
