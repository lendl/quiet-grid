package com.quietgrid.app.games.game2048

import com.quietgrid.app.core.Difficulty
import kotlin.random.Random
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

private val puzzle4 = Game2048Puzzle(difficulty = "medium", size = 4, fourSpawnChance = 0.0, targetTile = 2048)
private val puzzle2 = Game2048Puzzle(difficulty = "medium", size = 2, fourSpawnChance = 0.0, targetTile = 2048)

private fun board(vararg rows: List<Int?>) =
    Game2048Board(size = rows.size, tiles = rows.toList(), score = 0, moveCount = 0, status = Game2048Status.PLAYING)

private val emptyRow = listOf<Int?>(null, null, null, null)

class Game2048LogicTest {

    @Test
    fun `a new session starts playing with two tiles and no score`() {
        val session = createGame2048Session(Difficulty.MEDIUM, Random(1))

        assertEquals(2, session.board.tiles.flatten().count { it != null })
        assertEquals(0, session.board.score)
        assertEquals(Game2048Status.PLAYING, session.board.status)
    }

    @Test
    fun `sliding left compacts and merges a single row`() {
        val next = applyGame2048Move(board(listOf(2, 2, 4, null), emptyRow, emptyRow, emptyRow), puzzle4, Game2048Direction.LEFT, Random(1))

        assertEquals(listOf<Int?>(4, 4), next.tiles[0].take(2))
        assertEquals(4, next.score)
        assertEquals(1, next.moveCount)
    }

    @Test
    fun `a tile cannot merge twice in the same move`() {
        val next = applyGame2048Move(board(listOf(2, 2, 2, 2), emptyRow, emptyRow, emptyRow), puzzle4, Game2048Direction.LEFT, Random(1))

        assertEquals(listOf<Int?>(4, 4), next.tiles[0].take(2))
        assertEquals(8, next.score)
    }

    @Test
    fun `sliding right compacts toward the far edge`() {
        val next = applyGame2048Move(board(listOf(2, null, null, 2), emptyRow, emptyRow, emptyRow), puzzle4, Game2048Direction.RIGHT, Random(1))

        assertEquals(4, next.tiles[0][3])
    }

    @Test
    fun `sliding up merges down a column into the top row`() {
        val column = board(listOf(2, null, null, null), emptyRow, emptyRow, listOf(2, null, null, null))

        assertEquals(4, applyGame2048Move(column, puzzle4, Game2048Direction.UP, Random(1)).tiles[0][0])
    }

    @Test
    fun `sliding down merges a column into the bottom row`() {
        val column = board(listOf(2, null, null, null), emptyRow, emptyRow, listOf(2, null, null, null))

        assertEquals(4, applyGame2048Move(column, puzzle4, Game2048Direction.DOWN, Random(1)).tiles[3][0])
    }

    @Test
    fun `a move that changes nothing leaves the board untouched and does not spawn`() {
        val stuck = board(listOf(2, 4), listOf(4, 2))

        assertEquals(stuck, applyGame2048Move(stuck, puzzle2, Game2048Direction.LEFT, Random(1)))
    }

    @Test
    fun `reaching the target tile wins immediately`() {
        val next = applyGame2048Move(board(listOf(1024, 1024, null, null), emptyRow, emptyRow, emptyRow), puzzle4, Game2048Direction.LEFT, Random(1))

        assertEquals(Game2048Status.WON, next.status)
        assertEquals(2048, game2048BestTile(next))
    }

    @Test
    fun `a move that fills the last empty cell into a stuck arrangement is a loss`() {
        val next = applyGame2048Move(board(listOf(4, 8), listOf(16, null)), puzzle2, Game2048Direction.RIGHT, Random(1))

        assertEquals(listOf(listOf<Int?>(4, 8), listOf<Int?>(2, 16)), next.tiles)
        assertEquals(Game2048Status.LOST, next.status)
    }

    @Test
    fun `a full board with an available merge keeps playing`() {
        val next = applyGame2048Move(board(listOf(2, 8), listOf(16, null)), puzzle2, Game2048Direction.RIGHT, Random(1))

        assertEquals(listOf(listOf<Int?>(2, 8), listOf<Int?>(2, 16)), next.tiles)
        assertEquals(Game2048Status.PLAYING, next.status)
    }

    @Test
    fun `move detail reports both tiles of a merge on their target cell`() {
        val result = applyGame2048MoveDetailed(board(listOf(null, 2, 2, 4), emptyRow, emptyRow, emptyRow), puzzle4, Game2048Direction.LEFT, Random(1))

        val intoCorner = result.tileMoves.filter { it.toRow == 0 && it.toCol == 0 }.sortedBy { it.fromCol }
        assertEquals(
            listOf(Game2048TileMove(2, 0, 1, 0, 0, merged = false), Game2048TileMove(2, 0, 2, 0, 0, merged = true)),
            intoCorner,
        )
    }

    @Test
    fun `move detail reports a slide without a merge`() {
        val result = applyGame2048MoveDetailed(board(listOf(null, 2, 2, 4), emptyRow, emptyRow, emptyRow), puzzle4, Game2048Direction.LEFT, Random(1))

        assertEquals(Game2048TileMove(4, 0, 3, 0, 1, merged = false), result.tileMoves.single { it.fromCol == 3 })
    }

    @Test
    fun `move detail maps an up move onto the column`() {
        val single = board(emptyRow, listOf(2, null, null, null), emptyRow, emptyRow)

        val move = applyGame2048MoveDetailed(single, puzzle4, Game2048Direction.UP, Random(1)).tileMoves.single()

        assertEquals(Game2048TileMove(2, 1, 0, 0, 0, merged = false), move)
    }

    @Test
    fun `move detail maps a down move onto the column`() {
        val single = board(emptyRow, listOf(2, null, null, null), emptyRow, emptyRow)

        val move = applyGame2048MoveDetailed(single, puzzle4, Game2048Direction.DOWN, Random(1)).tileMoves.single()

        assertEquals(Game2048TileMove(2, 1, 0, 3, 0, merged = false), move)
    }

    @Test
    fun `a fresh session has no meaningful progress`() {
        assertFalse(game2048HasMeaningfulProgress(createGame2048Session(Difficulty.MEDIUM, Random(1))))
    }

    @Test
    fun `one move counts as meaningful progress`() {
        val session = createGame2048Session(Difficulty.MEDIUM, Random(1))

        assertTrue(game2048HasMeaningfulProgress(session.copy(board = session.board.copy(moveCount = 1))))
    }

    @Test
    fun `an endless run starts on a 4x4 board with two tiles and the stored best`() {
        val run = createGame2048EndlessSession(bestAtStart = 5000, random = Random(1))

        assertEquals(4, run.board.size)
        assertEquals(2, run.board.tiles.flatten().count { it != null })
        assertEquals(5000, run.bestAtStart)
        assertEquals(Game2048Status.PLAYING, run.board.status)
    }

    @Test
    fun `an endless run keeps playing after reaching 2048`() {
        val run = Game2048EndlessSession(board(listOf(1024, 1024, null, null), emptyRow, emptyRow, emptyRow), bestAtStart = 0)

        val next = applyGame2048EndlessMove(run, Game2048Direction.LEFT, Random(1)).board

        assertEquals(2048, game2048BestTile(next))
        assertEquals(Game2048Status.PLAYING, next.status)
    }

    @Test
    fun `an endless run is lost when no swipe can move the board`() {
        val run = Game2048EndlessSession(board(listOf(8, 16), listOf(32, null)), bestAtStart = 0)

        val next = applyGame2048EndlessMove(run, Game2048Direction.RIGHT, Random(1)).board

        assertEquals(Game2048Status.LOST, next.status)
    }

    @Test
    fun `five digit tiles use a smaller font than four digit tiles`() {
        assertTrue(game2048TileFontScale(16384) < game2048TileFontScale(8192))
    }
}
