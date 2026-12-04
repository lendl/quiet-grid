package com.quietgrid.cli.hashi

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.hashi.HashiBoard
import com.quietgrid.engine.hashi.classifyHashiDifficulty
import com.quietgrid.engine.hashi.countHashiSolutions
import com.quietgrid.engine.hashi.isHashiSolved
import com.quietgrid.engine.hashi.solveHashi
import com.quietgrid.engine.hashi.toBoard
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

class HashiGeneratorTest {
    private fun layout(difficulty: Difficulty, seed: Int) =
        assertNotNull(generateHashiLayout(hashiLayoutParamsFor(difficulty), Random(seed)), "$difficulty seed $seed")

    private fun HashiLayout.board() = HashiBoard(rows, cols, islands)

    @Test
    fun `a layout keeps islands apart`() {
        val layout = layout(Difficulty.MEDIUM, 0)
        val cells = layout.islands.map { it.row to it.col }.toSet()
        layout.islands.forEach { island ->
            assertTrue(listOf(0 to 1, 1 to 0).none { (dr, dc) -> (island.row + dr to island.col + dc) in cells }, "island at ${island.row},${island.col}")
        }
    }

    @Test
    fun `every island count in a layout matches its bridges`() {
        val layout = layout(Difficulty.MEDIUM, 0)
        assertTrue(isHashiSolved(layout.board(), layout.board().countsFromBridges(layout.bridges)))
    }

    @Test
    fun `the logic solver finishes a layout with one answer`() {
        mapOf(Difficulty.EASY to 0, Difficulty.MEDIUM to 0, Difficulty.HARD to 0, Difficulty.EXPERT to 2).forEach { (difficulty, seed) ->
            val board = layout(difficulty, seed).board()
            assertEquals(1, countHashiSolutions(board), "$difficulty")
            val solved = solveHashi(board)
            assertTrue(solved.solved, "$difficulty")
            assertTrue(isHashiSolved(board, assertNotNull(solved.counts, "$difficulty")), "$difficulty")
        }
    }

    @Test
    fun `the logic solver stalls on a layout with several answers`() {
        mapOf(Difficulty.EASY to 1, Difficulty.MEDIUM to 3, Difficulty.HARD to 2, Difficulty.EXPERT to 0).forEach { (difficulty, seed) ->
            val board = layout(difficulty, seed).board()
            assertTrue(countHashiSolutions(board) > 1, "$difficulty")
            assertFalse(solveHashi(board).solved, "$difficulty")
        }
    }

    @Test
    fun `seeded puzzles have one answer on every tier`() {
        seeded.forEach { (difficulty, entry) -> assertEquals(1, countHashiSolutions(entry.toBoard()), "$difficulty") }
    }

    @Test
    fun `seeded puzzles grade into the requested tier`() {
        seeded.forEach { (difficulty, entry) -> assertEquals(difficulty, classifyHashiDifficulty(solveHashi(entry.toBoard()))) }
    }

    @Test
    fun `seeded puzzle solutions match their island counts`() {
        seeded.forEach { (difficulty, entry) ->
            val board = entry.toBoard()
            assertTrue(isHashiSolved(board, board.countsFromBridges(entry.solution)), "$difficulty")
        }
    }
}

private val seeded by lazy {
    Difficulty.entries.associateWith { assertNotNull(generateHashiPuzzle(it, Random(it.ordinal + 1), maxAttempts = 50_000), "$it") }
}
