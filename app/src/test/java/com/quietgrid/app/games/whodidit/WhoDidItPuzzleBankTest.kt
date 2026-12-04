package com.quietgrid.app.games.whodidit

import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class WhoDidItPuzzleBankTest {
    private val entry = whoDidItSample("easy")

    @Test
    fun `a sample puzzle is playable`() {
        assertTrue(isPlayable(entry))
    }

    @Test
    fun `an unknown theme id is not playable`() {
        assertFalse(isPlayable(entry.copy(theme = "no-such-theme")))
    }

    @Test
    fun `a case index outside the theme is not playable`() {
        assertFalse(isPlayable(entry.copy(case = 9999)))
        assertFalse(isPlayable(entry.copy(case = -1)))
    }
}
