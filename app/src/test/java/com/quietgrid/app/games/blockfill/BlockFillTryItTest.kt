package com.quietgrid.app.games.blockfill

import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class BlockFillTryItTest {

    private val domino = assertNotNull(blockFillTryItTray()[0])
    private val tall = assertNotNull(blockFillTryItTray()[1])

    @Test
    fun `the flat piece in the bottom gap clears the row`() {
        val board = assertNotNull(blockFillTryItDrop(blockFillTryItStart(), domino, anchorRow = 7, anchorCol = 3))

        assertTrue(board[7].all { it == null })
    }

    @Test
    fun `a drop that completes no line is refused`() {
        assertNull(blockFillTryItDrop(blockFillTryItStart(), domino, anchorRow = 0, anchorCol = 0))
    }

    @Test
    fun `the tall piece then empties the board`() {
        val afterRow = assertNotNull(blockFillTryItDrop(blockFillTryItStart(), domino, anchorRow = 7, anchorCol = 3))
        val board = assertNotNull(blockFillTryItDrop(afterRow, tall, anchorRow = 5, anchorCol = 7))

        assertTrue(isBoardEmpty(board))
    }
}
