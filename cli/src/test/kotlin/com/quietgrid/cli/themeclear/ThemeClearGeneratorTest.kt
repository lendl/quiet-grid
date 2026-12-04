package com.quietgrid.cli.themeclear

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.themeclear.THEMECLEAR_TIERS
import com.quietgrid.engine.themeclear.ThemeClearDictionary
import com.quietgrid.engine.themeclear.ThemeClearSolver
import com.quietgrid.engine.themeclear.ThemeClearTheme
import com.quietgrid.engine.themeclear.ThemeClearTierSpec
import com.quietgrid.engine.themeclear.themeClearMeetsTier
import kotlin.random.Random
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeClearGeneratorTest {

    @Test
    fun `theme deficits count up to the target`() {
        val perTheme = mapOf("animals" to 28, "food" to 30, "space" to 3)
        assertEquals(mapOf("animals" to 2, "space" to 27, "home" to 30), themeClearThemeDeficits(perTheme, listOf("animals", "food", "space", "home"), 30))
    }

    @Test
    fun `theme deficits never go past the per-theme cap`() {
        val perTheme = mapOf("space" to 3)
        assertEquals(THEMECLEAR_MAX_PUZZLES_PER_THEME - 3, themeClearThemeDeficits(perTheme, listOf("space"), 500).getValue("space"))
    }

    @Test
    fun `rectangles allow both orientations`() {
        assertEquals(setOf(4 to 3, 3 to 4), themeClearRectangles(12).toSet())
    }

    @Test
    fun `prime letter counts have no rectangle`() {
        assertTrue(themeClearRectangles(13).isEmpty())
    }

    @Test
    fun `rectangles never exceed seven columns or a two to one ratio`() {
        assertEquals(listOf(8 to 6), themeClearRectangles(48))
    }

    @Test
    fun `drawn words meet the tier's minimum word count`() {
        assertTrue(drawnWords.size >= 3, "drew $drawnWords")
    }

    @Test
    fun `drawn words fit the tier's letter band`() {
        assertTrue(drawnWords.sumOf { it.length } in 12..16, "drew $drawnWords")
    }

    @Test
    fun `a candidate grid has one row per entry row and full rows`() {
        assertEquals(List(candidateEntry.rows) { candidateEntry.cols }, candidateEntry.grid.map { it.length })
    }

    @Test
    fun `a candidate grid holds exactly the intended letters`() {
        assertEquals(candidateEntry.words.joinToString("").toList().sorted(), candidateEntry.grid.joinToString("").toList().sorted())
    }

    @Test
    fun `a candidate id names the tier and theme`() {
        assertTrue(candidateEntry.id.startsWith("tc-easy-animals-"), candidateEntry.id)
    }

    @Test
    fun `a generated easy puzzle meets its tier on a full metrics run`() {
        val entry = assertNotNull(ThemeClearGenerator(listOf(ANIMALS), Random(0)).generate(Difficulty.EASY, "en"))
        val letters = entry.grid.joinToString("")
        assertTrue(themeClearMeetsTier(Difficulty.EASY, letters.length, ThemeClearSolver(ThemeClearDictionary(ANIMALS.words)).analyze(letters)), entry.id)
    }

    @Test
    fun `generate targets the requested theme`() {
        val food = ThemeClearTheme("food", listOf("RICE", "BEAN", "CORN", "LIME", "PEAR", "PLUM", "KALE", "TACO", "SOUP", "CAKE"))
        val entry = ThemeClearGenerator(listOf(ANIMALS, food), Random(0)).generate(Difficulty.EASY, "en", themeId = "food")
        assertEquals("food", assertNotNull(entry).themeId)
    }
}

private val ANIMALS = ThemeClearTheme("animals", listOf("BEAR", "LION", "WOLF", "DEER", "GOAT", "CRAB", "MOLE", "SEAL", "HARE", "LYNX"))

private val drawnWords by lazy {
    val spec = ThemeClearTierSpec(letters = 12..16, minWords = 3, minBlindSuccess = 0.0, maxBlindSuccess = 1.0)
    assertNotNull(drawThemeClearWords(ANIMALS.words, spec, Random(7)))
}

private val candidateEntry by lazy {
    val candidate = ThemeClearGenerator(listOf(ANIMALS), Random(0)).drawCandidate(THEMECLEAR_TIERS.getValue(Difficulty.EASY))
    assertNotNull(candidate).toEntry(Difficulty.EASY, "en", Random(3))
}
