package com.quietgrid.app.games.wordguess

import com.quietgrid.engine.wordguess.LetterState
import kotlin.test.assertEquals
import org.junit.Test

class WordGuessTryItTest {

    private fun start() = wordGuessTryItStart(target = "crane", first = "crate", locale = "en")

    @Test
    fun `the first guess shows only the swapped letter as absent`() {
        val feedback = start().guesses.single().feedback

        assertEquals(listOf(3), feedback.indices.filter { feedback[it] == LetterState.ABSENT })
    }

    @Test
    fun `typing the secret word wins`() {
        assertEquals(WordGuessStatus.WON, wordGuessTryItSubmit(start(), "crane").status)
    }

    @Test
    fun `running out of rows loses`() {
        val session = listOf("crave", "craze", "grade").fold(start()) { current, guess -> wordGuessTryItSubmit(current, guess) }

        assertEquals(WordGuessStatus.LOST, session.status)
    }
}
