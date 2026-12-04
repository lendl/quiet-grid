package com.quietgrid.engine.links

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LinksColoringTest {
    private val confusable = setOf(0 to 1, 2 to 3, 4 to 5)

    @Test
    fun `every pair gets its own color when the palette is big enough`() {
        val solution = assertNotNull(generateLinksSolution(9, 10, Random(25)))
        assertEquals(solution.size, assignLinksPairColors(9, solution, 14, confusable).toSet().size)
    }

    @Test
    fun `pairs that touch get colors that are not alike`() {
        val solution = assertNotNull(generateLinksSolution(9, 10, Random(25)))
        val colors = assignLinksPairColors(9, solution, 14, confusable)
        linksPairNeighbors(9, solution).forEachIndexed { pair, neighbors ->
            neighbors.forEach { other ->
                assertFalse((colors[pair] to colors[other]) in confusable, "pairs $pair and $other")
                assertFalse((colors[other] to colors[pair]) in confusable, "pairs $other and $pair")
            }
        }
    }

    @Test
    fun `a small palette is reused but never between touching pairs`() {
        val solution = assertNotNull(generateLinksSolution(9, 11, Random(25)))
        val colors = assignLinksPairColors(9, solution, 8, emptySet())
        assertTrue(colors.all { it in 0 until 8 })
        linksPairNeighbors(9, solution).forEachIndexed { pair, neighbors ->
            neighbors.forEach { other -> assertTrue(colors[pair] != colors[other], "pairs $pair and $other") }
        }
    }
}
