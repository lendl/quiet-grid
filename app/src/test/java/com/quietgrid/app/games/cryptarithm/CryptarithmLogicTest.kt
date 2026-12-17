package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.cryptarithm.CryptarithmLineStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val MEDIUM_ENTRY = CRYPTARITHM_MEDIUM_ENTRY
private val EASY_ENTRY = CRYPTARITHM_EASY_ENTRY

private fun CryptarithmSession.place(letter: Char, digit: Int, checkLines: Boolean = true): CryptarithmMove =
    placeCryptarithmDigit(selectCryptarithmLetter(this, letter), digit, checkLines)

class CryptarithmLogicTest {

    @Test
    fun `choosing a held digit empties the other letter`() {
        val first = createCryptarithmSession(MEDIUM_ENTRY).place('D', 4).session

        val move = first.place('F', 4)

        assertEquals('D', move.emptied)
        assertEquals(4, move.session.digits['F'])
        assertFalse('D' in move.session.digits)
    }

    @Test
    fun `undo after a move restores both letters`() {
        val first = createCryptarithmSession(MEDIUM_ENTRY).place('D', 4).session
        val moved = first.place('F', 4).session

        val undone = undoCryptarithm(moved)

        assertEquals(4, undone.digits['D'])
        assertFalse('F' in undone.digits)
    }

    @Test
    fun `a digit held by a given cannot be chosen`() {
        val session = selectCryptarithmLetter(createCryptarithmSession(EASY_ENTRY), 'F')

        val move = placeCryptarithmDigit(session, 7, checkLines = true)

        assertEquals(session, move.session)
    }

    @Test
    fun `zero is blocked on a leading letter`() {
        val session = selectCryptarithmLetter(createCryptarithmSession(MEDIUM_ENTRY), 'D')

        val move = placeCryptarithmDigit(session, 0, checkLines = true)

        assertEquals(session, move.session)
    }

    @Test
    fun `placing a digit drops it from other notes`() {
        val noted = toggleCryptarithmNote(selectCryptarithmLetter(createCryptarithmSession(MEDIUM_ENTRY), 'F'), 5)

        val moved = noted.place('D', 5).session

        assertEquals(emptySet(), moved.notes['F'].orEmpty())
    }

    @Test
    fun `a completed false line counts a mistake when checking`() {
        val first = createCryptarithmSession(MEDIUM_ENTRY).place('D', 5).session

        val move = first.place('F', 7)

        assertEquals(listOf(0 to CryptarithmLineStatus.FALSE), move.checkedLines)
        assertEquals(1, move.session.mistakes)
    }

    @Test
    fun `no line is checked when checking is off`() {
        val first = createCryptarithmSession(MEDIUM_ENTRY).place('D', 5, checkLines = false).session

        val move = first.place('F', 7, checkLines = false)

        assertEquals(emptyList(), move.checkedLines)
        assertEquals(0, move.session.mistakes)
    }

    @Test
    fun `changing a digit in a complete line checks it again`() {
        val complete = createCryptarithmSession(MEDIUM_ENTRY).place('D', 4).session.place('F', 7).session

        val move = complete.place('D', 5)

        assertEquals(listOf(0 to CryptarithmLineStatus.FALSE), move.checkedLines)
    }

    @Test
    fun `a hint lowers the score more than none`() {
        val withHint = cryptarithmScore(Difficulty.MEDIUM, hintsUsed = 1, mistakes = 0, elapsedSeconds = 60)
        val withoutHint = cryptarithmScore(Difficulty.MEDIUM, hintsUsed = 0, mistakes = 0, elapsedSeconds = 60)

        assertTrue(withHint < withoutHint)
    }

    @Test
    fun `score never goes below zero`() {
        assertEquals(0, cryptarithmScore(Difficulty.EXPERT, hintsUsed = 5, mistakes = 5, elapsedSeconds = 100_000))
    }
}
