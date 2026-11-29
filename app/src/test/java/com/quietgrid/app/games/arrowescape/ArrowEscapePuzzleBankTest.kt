package com.quietgrid.app.games.arrowescape

import com.quietgrid.app.core.Difficulty
import org.junit.Assert.assertEquals
import okio.Buffer
import org.junit.Test

class ArrowEscapePuzzleBankTest {
    @Test
    fun `pool decoding streams the array and keeps only the requested tier`() {
        val json = """[
            {"id":"a","difficulty":"easy","rows":2,"cols":2,"pieces":[{"cells":[[0,0],[0,1]],"headDirection":"right"}],"shape":"heart","mask":["##",".."]},
            {"id":"b","difficulty":"expert","rows":2,"cols":2,"pieces":[{"cells":[[1,0],[1,1]],"headDirection":"right"}]},
            {"id":"c","difficulty":"easy","rows":2,"cols":2,"pieces":[{"cells":[[1,1],[0,1]],"headDirection":"up"}]}
        ]"""
        val pool = decodeArrowEscapePool(Buffer().writeUtf8(json), Difficulty.EASY)
        assertEquals(listOf("a", "c"), pool.map { it.id })
        assertEquals(listOf("##", ".."), pool[0].mask)
    }
}
