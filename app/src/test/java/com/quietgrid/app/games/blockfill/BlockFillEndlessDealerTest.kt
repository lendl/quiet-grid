package com.quietgrid.app.games.blockfill

import kotlin.random.Random
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class BlockFillEndlessDealerTest {
    private val stack: BlockFillBoard = run {
        var board = createEmptyBoard()
        for (row in 0..2) for (col in 0..4) board = placePieceAt(board, listOf(0 to 0), row, col, BlockFillShapeFamily.STONE)
        board
    }

    private fun leftOrMax(board: BlockFillBoard, set: List<BlockFillPiece>) = fewestBlocksLeft(board, set) ?: Int.MAX_VALUE

    @Test
    fun `no steering inside the calm window`() {
        assertEquals(drawTray(endlessLevelFor(1).rules, stack, random = Random(1)), drawEndlessTray(stack, 1, 10, Random(1)))
    }

    @Test
    fun `steering builds a set that completes a nearly full line`() {
        var board = createEmptyBoard()
        for (col in 0 until BLOCKFILL_BOARD_SIZE - 1) board = placePieceAt(board, listOf(0 to 0), 0, col, BlockFillShapeFamily.STONE)
        val dealt = drawEndlessTray(board, 1, Random(1), steer = true).filterNotNull()
        val completesLine = dealt.any { piece ->
            findValidPlacements(board, piece.cells).any { (row, col) ->
                clearFullLines(placePieceAt(board, piece.cells, row, col, piece.family)).second > 0
            }
        }
        assertTrue(completesLine, "${dealt.map { it.shapeId }}")
    }

    @Test
    fun `steering deals a full set of three`() {
        var board = createEmptyBoard()
        for (col in 0 until BLOCKFILL_BOARD_SIZE - 1) board = placePieceAt(board, listOf(0 to 0), 0, col, BlockFillShapeFamily.STONE)
        assertEquals(3, drawEndlessTray(board, 1, Random(1), steer = true).filterNotNull().size)
    }

    @Test
    fun `steering hands out no single when no line is one cell short`() {
        val dealt = drawEndlessTray(stack, 1, Random(1), steer = true).filterNotNull()
        assertTrue(dealt.none { it.family == BlockFillShapeFamily.SINGLE }, "dealt ${dealt.map { it.shapeId }}")
    }

    @Test
    fun `steering hands out a single when it finishes a line`() {
        var gap = createEmptyBoard()
        for (col in 0 until BLOCKFILL_BOARD_SIZE - 1) gap = placePieceAt(gap, listOf(0 to 0), 0, col, BlockFillShapeFamily.STONE)
        val dealt = drawEndlessTray(gap, 1, Random(1), steer = true).filterNotNull()
        assertTrue(dealt.any { it.family == BlockFillShapeFamily.SINGLE }, "first helper should finish the row: ${dealt.map { it.shapeId }}")
    }

    @Test
    fun `steered sets follow the random draw`() {
        fun steered(seed: Int) = drawEndlessTray(stack, 1, Random(seed), steer = true).filterNotNull().map { it.shapeId }.sorted()
        assertNotEquals(steered(1), steered(2))
    }

    @Test
    fun `steered sets respect the level guarantee`() {
        val board = generateClutter(BlockFillClutterStyle.MIRROR, 16, Random(1))
        val dealt = drawEndlessTray(board, 9, Random(1), steer = true).filterNotNull()
        assertTrue(canPlaceAtLeast(board, dealt, 1), "${dealt.map { it.shapeId }}")
    }
}
