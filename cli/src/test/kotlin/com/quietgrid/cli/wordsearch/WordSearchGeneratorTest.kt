package com.quietgrid.cli.wordsearch

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.wordsearch.WordSearchPuzzleEntry
import com.quietgrid.engine.wordsearch.wordSearchAllowedSizes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WordSearchGeneratorTest {
    private val animalWords = TEST_ANIMALS.words.map { it.uppercase() }.toSet()

    private fun generate(rows: Int, cols: Int, difficulty: Difficulty, seed: Int): WordSearchPuzzleEntry =
        requireNotNull(generateWordSearchPuzzle(rows, cols, difficulty, listOf("en"), "animals", TEST_THEMES, Random(seed))) {
            "seed $seed made no $difficulty ${rows}x$cols puzzle"
        }

    @Test
    fun `seeded hard 13x13 puzzle places every word where its cells say`() {
        assertTrue("13x13 is not a hard size", (13 to 13) in wordSearchAllowedSizes(Difficulty.HARD))
        val entry = generate(13, 13, Difficulty.HARD, seed = 1)
        entry.words.forEach { word ->
            assertEquals("cells of ${word.word}", word.word, word.positions.joinToString("") { entry.grid[it.row][it.col] })
            val steps = word.positions.zipWithNext { a, b -> (b.row - a.row) to (b.col - a.col) }.toSet()
            assertEquals("${word.word} is not one straight line", 1, steps.size)
            val (dRow, dCol) = steps.single()
            assertTrue("${word.word} skips cells", dRow in -1..1 && dCol in -1..1)
        }
    }

    @Test
    fun `seeded easy 8x8 puzzle fills every cell and has a ws id`() {
        val entry = generate(8, 8, Difficulty.EASY, seed = 5)
        val gaps = entry.grid.flatten().count { it.isEmpty() || it == "#" }
        assertEquals("empty or reserved cells left in the grid", 0, gaps)
        assertTrue("id ${entry.id} lacks the ws- prefix", entry.id.startsWith("ws-"))
    }

    @Test
    fun `seeded puzzle uses only the requested theme's words`() {
        val entry = generate(8, 8, Difficulty.EASY, seed = 5)
        assertEquals("animals", entry.themeId)
        assertEquals(entry.themeId, entry.hiddenWord.clue)
        assertTrue("hidden word ${entry.hiddenWord.word} is not an animal", entry.hiddenWord.word in animalWords)
        val strangers = entry.words.map { it.word }.filter { it !in animalWords }
        assertEquals("words from outside the theme", emptyList<String>(), strangers)
    }
}
