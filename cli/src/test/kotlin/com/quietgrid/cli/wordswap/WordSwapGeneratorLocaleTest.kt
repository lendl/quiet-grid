package com.quietgrid.cli.wordswap

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.wordswap.words
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WordSwapGeneratorLocaleTest {
    private fun generate(locale: String, seed: Int) =
        requireNotNull(generateWordSwapPuzzle(Difficulty.EASY, locale, Random(seed))) { "seed $seed made no easy $locale puzzle" }

    @Test
    fun `seeded dutch puzzle uses dutch words and a dutch id`() {
        val puzzle = generate("nl", seed = 2)
        assertTrue("id ${puzzle.id} lacks the ws-nl-easy- prefix", puzzle.id.startsWith("ws-nl-easy-"))
        val dutch = loadWordSwapRankedWords("nl").take(2_500).toSet()
        val strangers = puzzle.words().filter { it !in dutch }
        assertEquals("words outside the dutch list", emptyList<String>(), strangers)
    }

    @Test
    fun `seeded english puzzle id carries no locale`() {
        val puzzle = generate("en", seed = 1)
        assertTrue("id ${puzzle.id} has the wrong shape", Regex("ws-easy-[0-9a-f]+").matches(puzzle.id))
    }

    @Test
    fun `bank file name carries the locale except for english`() {
        assertEquals("wordswap_puzzles.json", wordSwapBankFile("en"))
        assertEquals("wordswap_puzzles_pl.json", wordSwapBankFile("pl"))
    }
}
