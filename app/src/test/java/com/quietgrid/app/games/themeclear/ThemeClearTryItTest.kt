package com.quietgrid.app.games.themeclear

import com.quietgrid.engine.themeclear.ThemeClearDictionary
import com.quietgrid.engine.themeclear.ThemeClearSelectionState
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class ThemeClearTryItTest {

    private val puzzle = themeClearTryItPuzzle(bottom = "OWL", top = "CAT")
    private val dictionary = ThemeClearDictionary(puzzle.words)

    private fun spell(session: ThemeClearSession, word: String): ThemeClearSession =
        tcTilesForWord(session, word).fold(session) { current, tile -> themeClearTryItTap(current, tile, dictionary).first }

    @Test
    fun `spelling the first word clears it and points at the second`() {
        val session = spell(themeClearNewSession(puzzle), "OWL")

        assertEquals("CAT", themeClearTryItNextWord(session))
    }

    @Test
    fun `spelling both words empties the grid`() {
        val session = spell(spell(themeClearNewSession(puzzle), "OWL"), "CAT")

        assertTrue(tcIsCleared(session))
    }

    @Test
    fun `a letter that starts no word is dropped`() {
        val start = themeClearNewSession(puzzle)
        val wrongTile = tcTilesForWord(start, "T").single()
        val (session, state) = themeClearTryItTap(start, wrongTile, dictionary)

        assertEquals(ThemeClearSelectionState.NO_MATCH, state)
        assertTrue(session.selection.isEmpty())
    }
}
