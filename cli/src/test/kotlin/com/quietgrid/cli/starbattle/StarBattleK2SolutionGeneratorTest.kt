package com.quietgrid.cli.starbattle

import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class StarBattleK2SolutionGeneratorTest {
    private val solution = requireNotNull(generateStarBattleSolution(8, 2, random = Random(1))) { "seed 1 made no 8x8 k=2 solution" }

    @Test
    fun `seeded k=2 solution has two stars per row that do not touch`() {
        solution.forEachIndexed { row, cols ->
            assertEquals("stars in row $row", 2, cols.size)
            val (left, right) = cols.sorted()
            assertTrue(right - left >= 2, "row $row stars at $left and $right touch")
        }
    }

    @Test
    fun `seeded k=2 solution has no stars touching across rows`() {
        solution.zipWithNext().forEachIndexed { row, (above, below) ->
            for (a in above) for (b in below) {
                assertTrue(abs(a - b) >= 2, "star at ($row,$a) touches star at (${row + 1},$b)")
            }
        }
    }

    @Test
    fun `seeded k=2 solution has two stars per column`() {
        val perColumn = (0 until 8).map { col -> solution.count { col in it } }
        assertEquals(List(8) { 2 }, perColumn)
    }

    @Test
    fun `seeded 13x13 k=3 solution follows every rule`() {
        val threeStar = requireNotNull(generateStarBattleSolution(13, 3, random = Random(1)))
        threeStar.forEachIndexed { row, cols ->
            assertEquals("stars in row $row", 3, cols.size)
            cols.sorted().zipWithNext().forEach { (left, right) -> assertTrue(right - left >= 2, "row $row stars at $left and $right touch") }
        }
        threeStar.zipWithNext().forEachIndexed { row, (above, below) ->
            for (a in above) for (b in below) assertTrue(abs(a - b) >= 2, "star at ($row,$a) touches star at (${row + 1},$b)")
        }
        assertEquals(List(13) { 3 }, (0 until 13).map { col -> threeStar.count { col in it } })
    }
}
