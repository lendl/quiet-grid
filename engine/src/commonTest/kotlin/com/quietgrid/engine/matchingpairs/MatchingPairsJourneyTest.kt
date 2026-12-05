package com.quietgrid.engine.matchingpairs

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.journey.GridTransform
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class MatchingPairsJourneyTest {
    private fun icon(value: String) = MatchingPairsFace(icon = value)

    private fun pattern(color: Int, vararg cells: Int) =
        MatchingPairsFace(pattern = MatchingPairsPattern(color, cells.map { MatchingPairsMark(it, MatchingPairsShape.DOT) }))

    private fun iconBoard(difficulty: String, icons: List<String>): MatchingPairsPuzzleEntry {
        val shape = matchingPairsBoardShape(icons.size)
        return MatchingPairsPuzzleEntry("x", difficulty, shape.rows, shape.cols, icons.map(::icon), icons.indices.flatMap { listOf(it, it) })
    }

    private val mixedIcons = listOf("🐶", "🍎", "🍕", "🌙", "🎈", "⚽", "🚗", "🐝", "🐱", "🍐")

    @Test
    fun `two emoji from the same category look alike`() {
        assertTrue(matchingPairsLookAlike(icon("🐶"), icon("🐱")))
    }

    @Test
    fun `emoji from different categories do not look alike`() {
        assertFalse(matchingPairsLookAlike(icon("🐶"), icon("🍎")))
    }

    @Test
    fun `patterns one mark apart in the same colour look alike`() {
        assertTrue(matchingPairsLookAlike(pattern(1, 0, 4, 8), pattern(1, 0, 4, 7)))
    }

    @Test
    fun `the same patterns in different colours do not look alike`() {
        assertFalse(matchingPairsLookAlike(pattern(1, 0, 4, 8), pattern(2, 0, 4, 7)))
    }

    @Test
    fun `raw score ranks tier before pairs before look alikes`() {
        val mediumTen = iconBoard("medium", MATCHINGPAIRS_ICON_CATEGORIES.first().icons.take(10))
        val easyTen = iconBoard("easy", mixedIcons)
        val easyEightApart = iconBoard("easy", mixedIcons.take(8))
        val easyEightAlike = iconBoard("easy", listOf("🐶", "🐱", "🍎", "🍐", "🍕", "🌙", "🎈", "⚽"))

        assertTrue(matchingPairsRawScore(mediumTen) > matchingPairsRawScore(easyTen))
        assertTrue(matchingPairsRawScore(easyTen) > matchingPairsRawScore(easyEightAlike))
        assertTrue(matchingPairsRawScore(easyEightAlike) > matchingPairsRawScore(easyEightApart))
    }

    @Test
    fun `a transform moves cards but keeps faces and shape`() {
        val entry = generateMatchingPairsPuzzle(Difficulty.HARD, pairs = 12, random = Random(21))
        val moved = entry.transformed(GridTransform.ROTATE_180)

        assertEquals(entry.faces, moved.faces)
        assertEquals(entry.rows to entry.cols, moved.rows to moved.cols)
        assertNotEquals(entry.layout, moved.layout)
        assertEquals(entry.layout.reversed(), moved.layout)
        assertTrue(moved.layout.groupingBy { it }.eachCount().values.all { it == 2 })
    }

    @Test
    fun `the identity transform keeps the board`() {
        val entry = generateMatchingPairsPuzzle(Difficulty.EASY, pairs = 8, random = Random(22))
        assertEquals(entry, entry.transformed(GridTransform.IDENTITY))
    }
}
