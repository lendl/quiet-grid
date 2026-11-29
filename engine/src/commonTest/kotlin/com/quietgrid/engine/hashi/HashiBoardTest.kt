package com.quietgrid.engine.hashi

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class HashiBoardTest {
    private val plus = HashiBoard(
        5,
        5,
        listOf(
            HashiIsland(0, 2, 1),
            HashiIsland(2, 0, 1),
            HashiIsland(2, 4, 1),
            HashiIsland(4, 2, 1),
        ),
    )

    @Test
    fun `each island links to its nearest neighbour in every direction`() {
        assertEquals(2, plus.edges.size)
        assertTrue(plus.edgeIndex(0, 3) >= 0)
        assertTrue(plus.edgeIndex(1, 2) >= 0)
        assertEquals(-1, plus.edgeIndex(0, 1))
    }

    @Test
    fun `a horizontal and a vertical bridge through the same gap cross`() {
        val vertical = plus.edgeIndex(0, 3)
        val horizontal = plus.edgeIndex(1, 2)
        assertTrue(horizontal in plus.crossings[vertical])
        assertTrue(vertical in plus.crossings[horizontal])
    }

    @Test
    fun `islands block the line of sight`() {
        val board = HashiBoard(1, 5, listOf(HashiIsland(0, 0, 1), HashiIsland(0, 2, 2), HashiIsland(0, 4, 1)))
        assertEquals(-1, board.edgeIndex(0, 2))
        assertTrue(board.edgeIndex(0, 1) >= 0)
        assertTrue(board.edgeIndex(1, 2) >= 0)
    }

    private val line = HashiBoard(1, 5, listOf(HashiIsland(0, 0, 1), HashiIsland(0, 2, 2), HashiIsland(0, 4, 1)))

    private fun HashiBoard.counts(vararg bridges: Pair<Int, Int>): IntArray {
        val counts = IntArray(edges.size)
        bridges.forEach { (a, b) -> counts[edgeIndex(a, b)] = 1 }
        return counts
    }

    @Test
    fun `a matching connected layout is solved`() {
        assertTrue(isHashiSolved(line, line.counts(0 to 1, 1 to 2)), "single bridges along the line do not solve it")
    }

    @Test
    fun `wrong bridge count is not solved`() {
        assertFalse(isHashiSolved(line, line.counts(0 to 1)), "middle island with one of two bridges counts as solved")
    }

    @Test
    fun `crossing bridges are not solved`() {
        val connectedPlus = HashiBoard(
            5,
            5,
            listOf(
                HashiIsland(0, 2, 2),
                HashiIsland(4, 2, 1),
                HashiIsland(2, 0, 2),
                HashiIsland(2, 4, 1),
                HashiIsland(0, 0, 2),
            ),
        )
        val counts = connectedPlus.counts(0 to 1, 2 to 3, 4 to 0, 4 to 2)
        assertFalse(isHashiSolved(connectedPlus, counts), "crossing bridges count as solved")
    }

    @Test
    fun `disconnected is not solved`() {
        val pairs = HashiBoard(1, 7, listOf(HashiIsland(0, 0, 1), HashiIsland(0, 2, 1), HashiIsland(0, 4, 1), HashiIsland(0, 6, 1)))
        assertFalse(isHashiSolved(pairs, pairs.counts(0 to 1, 2 to 3)), "two separate pairs count as solved")
    }

    @Test
    fun `bridges round trip through edge counts`() {
        val board = HashiBoard(1, 5, listOf(HashiIsland(0, 0, 2), HashiIsland(0, 2, 3), HashiIsland(0, 4, 1)))
        val bridges = listOf(HashiBridge(0, 1, 2), HashiBridge(1, 2, 1))
        assertEquals(bridges, board.bridgesFromCounts(board.countsFromBridges(bridges)))
    }
}
