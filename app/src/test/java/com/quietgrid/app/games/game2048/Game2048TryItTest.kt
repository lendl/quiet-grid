package com.quietgrid.app.games.game2048

import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class Game2048TryItTest {

    @Test
    fun `the start board has nothing to join yet`() {
        assertFalse(game2048TryItReadyToJoin(game2048TryItStart()))
    }

    @Test
    fun `sliding left lines up two 4s`() {
        val board = game2048TryItSwipe(game2048TryItStart(), Game2048Direction.LEFT, Random(7)).board

        assertTrue(game2048TryItReadyToJoin(board))
    }

    @Test
    fun `joining the two 4s reaches the target`() {
        val random = Random(7)
        val lined = game2048TryItSwipe(game2048TryItStart(), Game2048Direction.LEFT, random).board
        val board = game2048TryItSwipe(lined, Game2048Direction.UP, random).board

        assertEquals(Game2048Status.WON, board.status)
    }
}
