package com.quietgrid.cli.wordswap

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.wordswap.WordSwapPuzzleEntry
import com.quietgrid.engine.wordswap.countWordSwapArrangements
import com.quietgrid.engine.wordswap.gradeWordSwapPuzzle
import com.quietgrid.engine.wordswap.solveWordSwap
import com.quietgrid.engine.wordswap.words
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

class WordSwapGeneratorTest {
    private fun generate(difficulty: Difficulty, locale: String = "en"): WordSwapPuzzleEntry =
        assertNotNull(generateWordSwapPuzzle(difficulty, locale, Random(0)), "seed 0 made no $difficulty $locale puzzle")

    @Test
    fun `seeded puzzles are solvable on every tier`() {
        Difficulty.entries.forEach { difficulty ->
            assertTrue(solveWordSwap(generate(difficulty)).solved, "$difficulty")
        }
    }

    @Test
    fun `seeded puzzles have one arrangement on every tier`() {
        Difficulty.entries.forEach { difficulty ->
            val puzzle = generate(difficulty)
            assertEquals(1, countWordSwapArrangements(puzzle.solution, puzzle.cols, puzzle.slots, puzzle.words()), "$difficulty")
        }
    }

    @Test
    fun `seeded puzzles grade into the requested tier`() {
        Difficulty.entries.forEach { difficulty ->
            assertEquals(difficulty, gradeWordSwapPuzzle(generate(difficulty)))
        }
    }

    @Test
    fun `a dutch puzzle uses only dutch words`() {
        val dutch = loadWordSwapRankedWords("nl").take(2_500).toSet()
        assertEquals(emptyList(), generate(Difficulty.EASY, "nl").words().filter { it !in dutch })
    }

    @Test
    fun `a dutch puzzle id carries the locale`() {
        assertTrue(generate(Difficulty.EASY, "nl").id.startsWith("ws-nl-easy-"))
    }

    @Test
    fun `an english puzzle id carries no locale`() {
        assertTrue(Regex("ws-easy-[0-9a-f]+").matches(generate(Difficulty.EASY).id))
    }
}
