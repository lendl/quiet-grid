package com.quietgrid.engine.starbattle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun solved(vararg steps: StarBattleSolveStep): StarBattleSolveResult =
    StarBattleSolveResult(solved = true, steps = listOf(StarBattleSolveStep(StarBattleTechnique.FORCED_PLACEMENT, 0)) + steps)

private fun step(technique: StarBattleTechnique) = StarBattleSolveStep(technique, 0)

private fun whatIf(depth: Int) = StarBattleSolveStep(StarBattleTechnique.CHAIN, depth)

class StarBattleDifficultyTest {
    @Test
    fun `unsolved result classifies as null`() {
        assertNull(classifyStarBattleGrade(StarBattleSolveResult(solved = false, steps = emptyList())))
    }

    @Test
    fun `forced stars confinement and cover checks are easy`() {
        assertEquals("easy", classifyStarBattleGrade(solved(step(StarBattleTechnique.CONFINEMENT), step(StarBattleTechnique.COVER))))
    }

    @Test
    fun `a room check is medium`() {
        assertEquals("medium", classifyStarBattleGrade(solved(step(StarBattleTechnique.TOUCH))))
    }

    @Test
    fun `pairing two units is medium`() {
        assertEquals("medium", classifyStarBattleGrade(solved(step(StarBattleTechnique.PAIRING))))
    }

    @Test
    fun `pairing three units is hard`() {
        assertEquals("hard", classifyStarBattleGrade(solved(step(StarBattleTechnique.TRIPLE_PAIRING))))
    }

    @Test
    fun `two by two blocks are hard`() {
        assertEquals("hard", classifyStarBattleGrade(solved(step(StarBattleTechnique.BLOCKS))))
    }

    @Test
    fun `a what-if of depth three is hard`() {
        assertEquals("hard", classifyStarBattleGrade(solved(whatIf(3))))
    }

    @Test
    fun `a what-if of depth four is expert`() {
        assertEquals("expert", classifyStarBattleGrade(solved(whatIf(4))))
    }

    @Test
    fun `pairing four or more units is expert`() {
        assertEquals("expert", classifyStarBattleGrade(solved(step(StarBattleTechnique.LARGE_PAIRING))))
    }

    @Test
    fun `mixed counting is expert`() {
        assertEquals("expert", classifyStarBattleGrade(solved(step(StarBattleTechnique.MIXED_COUNTING))))
    }

    @Test
    fun `many room checks never reach hard`() {
        val steps = List(40) { step(StarBattleTechnique.TOUCH) }.toTypedArray()
        assertEquals("medium", classifyStarBattleGrade(solved(*steps)))
    }

    @Test
    fun `analyzeStarBattleSolveResult reports the deepest what-if and the steps of each tier`() {
        val profile = analyzeStarBattleSolveResult(
            solved(step(StarBattleTechnique.TOUCH), step(StarBattleTechnique.BLOCKS), whatIf(2), StarBattleSolveStep(StarBattleTechnique.CHAIN, 5, searchWidth = 4)),
        )
        assertEquals(3, profile.tierRank)
        assertEquals(5, profile.maxChainDepth)
        assertEquals(1, profile.expertRepeats)
        assertEquals(2, profile.hardRepeats)
        assertEquals(2, profile.chainRepeats)
        assertEquals(1, profile.touchRepeats)
        assertEquals(4, profile.maxSearchWidth)
    }

    @Test
    fun `two-star boards smaller than 9x9 get no tier`() {
        val stripes8 = List(8) { row -> List(8) { row } }
        assertNull(classifyStarBattlePuzzle(8, 2, stripes8, solved()))
    }

    @Test
    fun `regions of three cells are too small for hard and expert`() {
        val tinyRegion = tinyRegionStripes(size = 9, regionCells = 3)
        assertFalse(meetsStarBattleRegionShape("expert", 9, tinyRegion))
        assertTrue(meetsStarBattleRegionShape("medium", 9, tinyRegion))
    }

    @Test
    fun `an expert puzzle with a region of three cells gets no tier instead of a lower one`() {
        assertNull(classifyStarBattlePuzzle(9, 2, tinyRegionStripes(size = 9, regionCells = 3), solved(whatIf(5))))
    }

    @Test
    fun `a medium puzzle may keep a region of three cells`() {
        assertEquals("medium", classifyStarBattlePuzzle(9, 2, tinyRegionStripes(size = 9, regionCells = 3), solved(step(StarBattleTechnique.TOUCH))))
    }

    @Test
    fun `three-star puzzles may be easy`() {
        val stripes13 = List(13) { row -> List(13) { row } }
        assertEquals("easy", classifyStarBattlePuzzle(13, 3, stripes13, solved()))
    }

    @Test
    fun `three-star boards smaller than 13x13 get no tier`() {
        val stripes12 = List(12) { row -> List(12) { row } }
        assertNull(classifyStarBattlePuzzle(12, 3, stripes12, solved()))
    }

    @Test
    fun `three-star regions need six cells for hard and expert`() {
        assertNull(classifyStarBattlePuzzle(13, 3, tinyRegionStripes(size = 13, regionCells = 5), solved(whatIf(5))))
    }

    @Test
    fun `starBattleRegionsInOneLine counts regions whose stars share a row or a column`() {
        val regions = listOf(
            listOf(0, 0, 1, 1),
            listOf(0, 0, 1, 1),
            listOf(2, 2, 3, 3),
            listOf(2, 2, 3, 3),
        )
        val solution = listOf(listOf(0, 2), listOf(1, 3), listOf(0, 1), listOf(2, 3))
        assertEquals(2, starBattleRegionsInOneLine(regions, solution))
    }
}

private fun tinyRegionStripes(size: Int, regionCells: Int): List<List<Int>> =
    List(size) { row -> if (row == 0) List(size) { col -> if (col < regionCells) 0 else 1 } else List(size) { row } }
