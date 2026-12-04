package com.quietgrid.cli.wordswap

import com.quietgrid.engine.core.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Test

class WordSwapGeneratorLocaleTest {
    @Test
    fun `english bank and ids carry no locale`() {
        assertEquals("wordswap_puzzles.json" to "ws-easy", wordSwapBankFile("en") to wordSwapIdPrefix("en", Difficulty.EASY))
    }

    @Test
    fun `other languages put the locale in the bank file and id`() {
        assertEquals("wordswap_puzzles_pl.json" to "ws-pl-hard", wordSwapBankFile("pl") to wordSwapIdPrefix("pl", Difficulty.HARD))
    }
}
