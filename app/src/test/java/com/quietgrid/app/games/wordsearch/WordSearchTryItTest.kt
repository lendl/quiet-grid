package com.quietgrid.app.games.wordsearch

import com.quietgrid.engine.wordsearch.WSCellRef
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.Test

class WordSearchTryItTest {

    private val puzzle = wordSearchTryItPuzzle("SUN", "SKY", "SEA")

    private fun drag(session: WordSearchSession, cells: List<WSCellRef>): WordSearchSession {
        val started = assertNotNull(wsBeginSelection(session, cells.first()))
        val moved = wsUpdateSelection(started, cells.last()) ?: started
        return assertNotNull(wsCommitSelection(moved))
    }

    private fun findBothWords(): WordSearchSession =
        puzzle.words.fold(wordSearchTryItSession(puzzle)) { session, word -> drag(session, word.positions) }

    @Test
    fun `the leftover row spells the hidden word`() {
        val leftover = puzzle.hiddenWord.positions.joinToString("") { puzzle.grid[it.row][it.col] }

        assertEquals("SKY", leftover)
    }

    @Test
    fun `finding the first word moves to the second`() {
        val session = drag(wordSearchTryItSession(puzzle), puzzle.words[0].positions)

        assertEquals(WordSearchTryItStep.SECOND, wordSearchTryItCurrentStep(session))
    }

    @Test
    fun `finding both words turns on hidden word mode`() {
        assertEquals(WordSearchTryItStep.HIDDEN, wordSearchTryItCurrentStep(findBothWords()))
    }

    @Test
    fun `tapping the hidden letters in order solves the puzzle`() {
        val session = puzzle.hiddenWord.positions.fold(findBothWords()) { current, cell ->
            assertNotNull(wsInputHiddenWordCell(current, cell))
        }

        assertNull(wordSearchTryItCurrentStep(session))
    }
}
