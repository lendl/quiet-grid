package com.quietgrid.engine.wordsearch

import kotlin.test.Test
import kotlin.test.assertEquals

class WordSearchGridUtilsTest {
    @Test
    fun `directionToDelta maps each of the 8 directions to its row and col step`() {
        val expected = mapOf(
            WordSearchDirection.RIGHT to (0 to 1),
            WordSearchDirection.LEFT to (0 to -1),
            WordSearchDirection.DOWN to (1 to 0),
            WordSearchDirection.UP to (-1 to 0),
            WordSearchDirection.DOWN_RIGHT to (1 to 1),
            WordSearchDirection.DOWN_LEFT to (1 to -1),
            WordSearchDirection.UP_RIGHT to (-1 to 1),
            WordSearchDirection.UP_LEFT to (-1 to -1),
        )
        assertEquals(expected, directionToDelta)
    }

    @Test
    fun `toGridKey gives every cell of a 3x999 grid its own key`() {
        val cells = (0 until 3).flatMap { row -> (0 until 999).map { col -> WSCellRef(row, col) } }
        assertEquals(cells.size, cells.map(::toGridKey).toSet().size)
    }
}
