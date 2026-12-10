package com.quietgrid.engine.starbattle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun solveOf(chains: Int = 0, touches: Int = 0, depth: Int = 3): StarBattleSolveResult {
    val steps = mutableListOf(StarBattleSolveStep(StarBattleTechnique.FORCED_PLACEMENT, 0))
    repeat(touches) { steps.add(StarBattleSolveStep(StarBattleTechnique.TOUCH, 0)) }
    repeat(chains) { steps.add(StarBattleSolveStep(StarBattleTechnique.CHAIN, depth)) }
    return StarBattleSolveResult(solved = true, steps = steps)
}

class StarBattleDifficultyTest {
    @Test
    fun `unsolved result classifies as null`() {
        assertNull(classifyStarBattleGrade(StarBattleSolveResult(solved = false, steps = emptyList())))
    }

    @Test
    fun `a few touch steps and no chains is easy`() {
        assertEquals("easy", classifyStarBattleGrade(solveOf(touches = 6)))
    }

    @Test
    fun `seven touch steps make a puzzle medium`() {
        assertEquals("medium", classifyStarBattleGrade(solveOf(touches = 7)))
    }

    @Test
    fun `twenty touch steps make a puzzle hard`() {
        assertEquals("medium", classifyStarBattleGrade(solveOf(touches = 19)))
        assertEquals("hard", classifyStarBattleGrade(solveOf(touches = 20)))
    }

    @Test
    fun `one to four chains make a puzzle hard`() {
        assertEquals("hard", classifyStarBattleGrade(solveOf(chains = 1)))
        assertEquals("hard", classifyStarBattleGrade(solveOf(chains = 4)))
    }

    @Test
    fun `five chains make a puzzle expert`() {
        assertEquals("expert", classifyStarBattleGrade(solveOf(chains = 5)))
    }

    @Test
    fun `touch steps alone never reach expert`() {
        assertEquals("hard", classifyStarBattleGrade(solveOf(touches = 40)))
    }

    @Test
    fun `analyzeStarBattleSolveResult counts touch and chain steps apart`() {
        val profile = analyzeStarBattleSolveResult(solveOf(chains = 2, touches = 4, depth = 5))
        assertEquals(2, profile.chainRepeats)
        assertEquals(4, profile.touchRepeats)
        assertEquals(5, profile.maxChainDepth)
    }

    @Test
    fun `two-star boards smaller than 9x9 get no tier`() {
        val stripes8 = List(8) { row -> List(8) { row } }
        assertNull(classifyStarBattlePuzzle(8, 2, stripes8, solveOf(touches = 3)))
    }

    @Test
    fun `regions of three cells are too small for hard and expert`() {
        val tinyRegion = tinyRegionStripes(size = 9, regionCells = 3)
        assertFalse(meetsStarBattleRegionShape("expert", 9, tinyRegion))
        assertTrue(meetsStarBattleRegionShape("medium", 9, tinyRegion))
    }

    @Test
    fun `a chain puzzle with a region of three cells gets no tier instead of a lower one`() {
        assertNull(classifyStarBattlePuzzle(9, 2, tinyRegionStripes(size = 9, regionCells = 3), solveOf(chains = 6)))
    }

    @Test
    fun `a medium puzzle may keep a region of three cells`() {
        assertEquals("medium", classifyStarBattlePuzzle(9, 2, tinyRegionStripes(size = 9, regionCells = 3), solveOf(touches = 7)))
    }

    @Test
    fun `three-star puzzles grade on the same scale at 13x13`() {
        val stripes13 = List(13) { row -> List(13) { row } }
        assertEquals("expert", classifyStarBattlePuzzle(13, 3, stripes13, solveOf(chains = 5)))
        assertEquals("hard", classifyStarBattlePuzzle(13, 3, stripes13, solveOf(chains = 1)))
    }

    @Test
    fun `three-star puzzles that solve at medium get no tier`() {
        val stripes13 = List(13) { row -> List(13) { row } }
        assertNull(classifyStarBattlePuzzle(13, 3, stripes13, solveOf(touches = 7)))
    }

    @Test
    fun `three-star boards smaller than 13x13 get no tier`() {
        val stripes12 = List(12) { row -> List(12) { row } }
        assertNull(classifyStarBattlePuzzle(12, 3, stripes12, solveOf(chains = 5)))
    }

    @Test
    fun `three-star regions need six cells for hard and expert`() {
        assertNull(classifyStarBattlePuzzle(13, 3, tinyRegionStripes(size = 13, regionCells = 5), solveOf(chains = 5)))
    }
}

private fun tinyRegionStripes(size: Int, regionCells: Int): List<List<Int>> =
    List(size) { row -> if (row == 0) List(size) { col -> if (col < regionCells) 0 else 1 } else List(size) { row } }
