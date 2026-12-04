package com.quietgrid.cli.arrowescape

import com.quietgrid.engine.arrowescape.ARROW_DIRECTION_DELTA
import com.quietgrid.engine.arrowescape.ArrowEscapePiece
import com.quietgrid.engine.arrowescape.CellCoord
import com.quietgrid.engine.arrowescape.buildDependencyGraph
import com.quietgrid.engine.arrowescape.computeCorridor
import com.quietgrid.engine.arrowescape.profileArrowEscapePuzzle
import com.quietgrid.engine.arrowescape.solveArrowEscape
import com.quietgrid.engine.core.Difficulty
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

private val size = 18
private val params = ArrowEscapeTrailOptimizerParams(iterations = 1500)
private val fill by lazy {
    assertNotNull(fillCoverage(size, size, ARROW_ESCAPE_FILL_PARAMS_BY_DIFFICULTY.getValue(Difficulty.EXPERT), 0.03, Random(0)))
}
private val optimized by lazy { reduceArrowEscapeTrail(fill.pieces, size, size, params, Random(1)) }

class ArrowEscapeTrailOptimizerTest {
    @Test
    fun `optimizing lowers the trail share`() {
        val before = profileArrowEscapePuzzle(fill.pieces, size, size).trailShare
        val after = profileArrowEscapePuzzle(optimized, size, size).trailShare
        assertTrue(after < before, "trail share went from $before to $after")
    }

    @Test
    fun `optimized boards keep every cell exactly once`() {
        assertEquals(fill.pieces.flatMap { it.cells }.sortedWith(compareBy({ it.row }, { it.col })), optimized.flatMap { it.cells }.sortedWith(compareBy({ it.row }, { it.col })))
    }

    @Test
    fun `optimized boards stay solvable`() {
        assertTrue(solveArrowEscape(optimized, size, size).solvable)
    }

    @Test
    fun `optimized boards keep the piece count in range`() {
        assertTrue(optimized.size.toDouble() in fill.pieces.size * params.minPieceRatio..fill.pieces.size * params.maxPieceRatio)
    }

    @Test
    fun `optimizing never adds arrows that are free from the start`() {
        val freeAtStart = { pieces: List<ArrowEscapePiece> ->
            buildDependencyGraph(pieces, size, size).dependsOn.count { it.isEmpty() }
        }
        assertTrue(freeAtStart(optimized) <= freeAtStart(fill.pieces))
    }

    @Test
    fun `optimized pieces stay within the length limit`() {
        assertEquals(emptyList(), optimized.filter { it.cells.size !in 2..params.maxPieceLength })
    }

    @Test
    fun `optimized pieces are connected`() {
        optimized.forEach { piece ->
            piece.cells.zipWithNext().forEach { (a, b) -> assertEquals(1, abs(a.row - b.row) + abs(a.col - b.col), "$a to $b") }
        }
    }

    @Test
    fun `optimized pieces enter their head straight`() {
        optimized.forEach { piece ->
            val head = piece.cells.last()
            val (dr, dc) = ARROW_DIRECTION_DELTA.getValue(piece.headDirection)
            assertEquals(CellCoord(head.row - dr, head.col - dc), piece.cells[piece.cells.size - 2], "piece ending at $head")
        }
    }

    @Test
    fun `optimized pieces never point into their own body`() {
        optimized.forEach { piece ->
            val head = piece.cells.last()
            assertTrue(computeCorridor(head.row, head.col, piece.headDirection, size, size).none { it in piece.cells }, "piece ending at $head")
        }
    }
}
