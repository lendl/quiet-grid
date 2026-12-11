package com.quietgrid.app.games.guessbynumbers

import kotlin.test.assertEquals
import org.junit.Test

class GuessByNumbersTryItTest {

    private fun start() = guessByNumbersTryItStart(target = "cat", clues = listOf("car", "cot"), locale = "en")

    @Test
    fun `both clue rows show two exact letters`() {
        assertEquals(listOf(2, 2), start().guesses.map { it.exact })
    }

    @Test
    fun `typing the secret word wins`() {
        assertEquals(GuessByNumbersStatus.WON, guessByNumbersTryItSubmit(start(), "cat").status)
    }

    @Test
    fun `running out of rows loses`() {
        val session = listOf("cut", "bat").fold(start()) { current, guess -> guessByNumbersTryItSubmit(current, guess) }

        assertEquals(GuessByNumbersStatus.LOST, session.status)
    }
}
