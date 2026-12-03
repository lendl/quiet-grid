package com.quietgrid.app.games.arrowescape

import com.quietgrid.app.core.Difficulty
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val BANK = """[
    {"id":"a","difficulty":"easy","rows":2,"cols":2,"pieces":[{"cells":[[0,0],[0,1]],"headDirection":"right"}],"shape":"heart","mask":["##",".."],"rating":7},
    {"id":"b","difficulty":"expert","rows":2,"cols":2,"pieces":[{"cells":[[1,0],[1,1]],"headDirection":"right"}]},
    {"id":"c","difficulty":"easy","rows":2,"cols":2,"pieces":[{"cells":[[1,1],[0,1]],"headDirection":"up"}]}
]"""

class ArrowEscapePuzzleBankTest {
    @Test
    fun `index decoding keeps only the requested tier`() {
        val index = decodeArrowEscapeIndex(Buffer().writeUtf8(BANK), Difficulty.EASY)
        assertEquals(listOf(ArrowEscapeIndexEntry("a", "easy", 7), ArrowEscapeIndexEntry("c", "easy")), index)
    }

    @Test
    fun `entry decoding returns the full board for a matching id`() {
        val entry = decodeArrowEscapeEntry(Buffer().writeUtf8(BANK), Difficulty.EASY, "a")
        assertEquals(listOf("##", ".."), entry?.mask)
    }

    @Test
    fun `entry decoding skips an id from another tier`() {
        assertNull(decodeArrowEscapeEntry(Buffer().writeUtf8(BANK), Difficulty.EASY, "b"))
    }
}
