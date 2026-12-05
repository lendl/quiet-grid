package com.quietgrid.engine.matchingpairs

import com.quietgrid.engine.core.Difficulty
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MatchingPairsGeneratorTest {
    @Test
    fun `easy board is valid and mixes icon categories`() {
        val entry = generateMatchingPairsPuzzle(Difficulty.EASY, pairs = 10, random = Random(11))
        assertEquals(emptyList(), matchingPairsProblems(entry))
        assertEquals(Difficulty.EASY, classifyMatchingPairsDifficulty(entry))
        val perCategory = entry.faces.groupingBy { face -> face.icon?.let(::matchingPairsIconCategory) }.eachCount()
        assertTrue(perCategory.values.all { it <= 2 })
    }

    @Test
    fun `medium board is valid and takes every icon from one category`() {
        val entry = generateMatchingPairsPuzzle(Difficulty.MEDIUM, pairs = 12, random = Random(12))
        assertEquals(emptyList(), matchingPairsProblems(entry))
        assertEquals(Difficulty.MEDIUM, classifyMatchingPairsDifficulty(entry))
    }

    @Test
    fun `hard board is valid and every face has a same coloured near miss`() {
        val entry = generateMatchingPairsPuzzle(Difficulty.HARD, pairs = 15, random = Random(13))
        assertEquals(emptyList(), matchingPairsProblems(entry))
        assertEquals(Difficulty.HARD, classifyMatchingPairsDifficulty(entry))
        entry.faces.forEach { assertNotNull(it.pattern) }
        entry.faces.forEachIndexed { index, face ->
            assertTrue(entry.faces.indices.any { other -> other != index && matchingPairsLookAlike(face, entry.faces[other]) })
        }
    }

    @Test
    fun `expert board is valid and every face is one dot move from another`() {
        val entry = generateMatchingPairsPuzzle(Difficulty.EXPERT, pairs = 18, random = Random(14))
        assertEquals(emptyList(), matchingPairsProblems(entry))
        assertEquals(Difficulty.EXPERT, classifyMatchingPairsDifficulty(entry))
        val cellSets = entry.faces.map { face -> assertNotNull(face.pattern).marks.map { it.cell }.toSet() }
        cellSets.forEach { cells ->
            assertTrue(cellSets.any { other -> other != cells && (cells - other).size == 1 && (other - cells).size == 1 })
        }
    }

    @Test
    fun `board shape matches the pair count`() {
        val entry = generateMatchingPairsPuzzle(Difficulty.EASY, pairs = 8, random = Random(15))
        assertEquals(4, entry.rows)
        assertEquals(4, entry.cols)
        assertEquals(16, entry.layout.size)
    }

    @Test
    fun `a face drawn twice is reported`() {
        val face = MatchingPairsFace(icon = "🐶")
        val entry = MatchingPairsPuzzleEntry("x", "easy", 4, 4, List(8) { face }, (0 until 8).flatMap { listOf(it, it) })
        assertTrue("two faces look the same without colour" in matchingPairsProblems(entry))
    }
}
