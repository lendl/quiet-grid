package com.quietgrid.engine.links

import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LinksSolverTest {
    private val generated7 = assertNotNull(generateLinksSolution(7, 7, Random(2)))

    @Test
    fun `a board with one way to fill it has one solution`() {
        val count = countLinksSolutions(3, listOf(listOf(0, 2), listOf(3, 4)))
        assertEquals(1 to true, count.solutions to count.exhausted)
    }

    @Test
    fun `a board that can be filled two ways reports two solutions`() {
        assertEquals(2, countLinksSolutions(3, listOf(listOf(0, 8))).solutions)
    }

    @Test
    fun `a board that cannot be filled has no solution`() {
        assertEquals(0, countLinksSolutions(3, listOf(listOf(0, 8), listOf(2, 6))).solutions)
    }

    @Test
    fun `a generated solution is a valid answer to its own endpoints`() {
        assertTrue(isValidLinksSolution(7, linksEndpointsOf(generated7), generated7))
    }

    @Test
    fun `generated pipes are never shorter than the minimum`() {
        assertEquals(emptyList(), generated7.filter { it.size < LINKS_MIN_PATH_LENGTH })
    }

    @Test
    fun `generated pipes never touch themselves`() {
        generated7.forEachIndexed { color, path ->
            path.forEachIndexed { i, a ->
                path.forEachIndexed { j, b ->
                    if (abs(i - j) > 1) assertTrue(!linksAreAdjacent(a, b, 7), "pipe $color touches itself at $a and $b")
                }
            }
        }
    }

    @Test
    fun `the solver finds an answer for generated endpoints`() {
        val solution = assertNotNull(generateLinksSolution(5, 5, Random(0)))
        assertEquals(1, countLinksSolutions(5, linksEndpointsOf(solution), cap = 1).solutions)
    }
}
