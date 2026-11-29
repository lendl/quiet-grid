package com.quietgrid.cli.starbattle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class StarBattleK2SolutionGeneratorTest {
    private val solution = requireNotNull(generateStarBattleSolution(8, 2, random = Random(1))) { "seed 1 made no 8x8 k=2 solution" }

    @Test
    fun `seeded k=2 solution has two stars per row that do not touch`() {
        solution.forEachIndexed { row, cols ->
            assertEquals("stars in row $row", 2, cols.size)
            val (left, right) = cols.sorted()
            assertTrue("row $row stars at $left and $right touch", right - left >= 2)
        }
    }

    @Test
    fun `seeded k=2 solution has no stars touching across rows`() {
        solution.zipWithNext().forEachIndexed { row, (above, below) ->
            for (a in above) for (b in below) {
                assertTrue("star at ($row,$a) touches star at (${row + 1},$b)", abs(a - b) >= 2)
            }
        }
    }

    @Test
    fun `seeded k=2 solution has two stars per column`() {
        val perColumn = (0 until 8).map { col -> solution.count { col in it } }
        assertEquals(List(8) { 2 }, perColumn)
    }
}
