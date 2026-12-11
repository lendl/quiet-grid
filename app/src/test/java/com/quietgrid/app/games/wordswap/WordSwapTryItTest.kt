package com.quietgrid.app.games.wordswap

import com.quietgrid.engine.wordswap.WordSwapMove
import com.quietgrid.engine.wordswap.wordSwapSolvedSlots
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

class WordSwapTryItTest {

    private val puzzle = wordSwapTryItPuzzle("CAT", "DOG")

    @Test
    fun `the start board has no finished word`() {
        assertTrue(wordSwapSolvedSlots(puzzle, puzzle.start).isEmpty())
    }

    @Test
    fun `the swap between the words finishes the first word`() {
        val session = assertNotNull(applyWordSwapTiles(createWordSwapSession(puzzle), WordSwapMove(1, puzzle.cols + 1)))

        assertEquals(setOf(0), wordSwapSolvedSlots(puzzle, session.board))
    }

    @Test
    fun `two swaps solve the board`() {
        val first = assertNotNull(applyWordSwapTiles(createWordSwapSession(puzzle), WordSwapMove(1, puzzle.cols + 1)))
        val second = assertNotNull(applyWordSwapTiles(first, WordSwapMove(puzzle.cols, puzzle.cols + 2)))

        assertEquals(WordSwapStatus.WON, second.status)
    }
}
