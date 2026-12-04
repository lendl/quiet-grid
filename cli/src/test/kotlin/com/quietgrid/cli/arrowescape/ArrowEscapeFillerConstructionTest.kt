package com.quietgrid.cli.arrowescape

import com.quietgrid.engine.arrowescape.ARROW_DIRECTION_DELTA
import com.quietgrid.engine.arrowescape.ArrowEscapePiece
import com.quietgrid.engine.arrowescape.CellCoord
import com.quietgrid.engine.arrowescape.computeCorridor
import com.quietgrid.engine.arrowescape.profileArrowEscapePuzzle
import kotlin.math.ceil
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

private val TEST_PARAMS = ArrowEscapeFillParams(borderExitRate = 0.1, depthGreed = 0.4)

private fun fill(rows: Int, cols: Int, params: ArrowEscapeFillParams = TEST_PARAMS): FillResult =
    assertNotNull(fillCoverage(rows, cols, params, 0.03, Random(0)), "seed 0 made no ${rows}x$cols fill")

private fun turnRatio(piece: ArrowEscapePiece): Double {
    val steps = piece.cells.zipWithNext { a, b -> (b.row - a.row) to (b.col - a.col) }
    val turns = steps.zipWithNext().count { (a, b) -> a != b }
    return turns.toDouble() / (steps.size - 1)
}

private fun borderExitShare(params: ArrowEscapeFillParams) =
    profileArrowEscapePuzzle(fill(16, 16, params).pieces, 16, 16, runs = 1).borderExitShare

private fun depthRatio(params: ArrowEscapeFillParams) =
    profileArrowEscapePuzzle(fill(16, 16, params).pieces, 16, 16, runs = 1).let { it.rounds.toDouble() / it.pieceCount }

class ArrowEscapeFillerConstructionTest {
    @Test
    fun `filler pieces go straight more often than they turn`() {
        val meanTurnRatio = fill(16, 16).pieces.filter { it.cells.size >= 3 }.map(::turnRatio).average()
        assertTrue(meanTurnRatio < 0.5, "mean turn ratio was $meanTurnRatio")
    }

    @Test
    fun `every filler piece has at least two cells`() {
        assertEquals(emptyList(), fill(16, 16).pieces.filter { it.cells.size < 2 })
    }

    @Test
    fun `every filler piece enters its head straight`() {
        fill(16, 16).pieces.forEach { piece ->
            val head = piece.cells.last()
            val (dr, dc) = ARROW_DIRECTION_DELTA.getValue(piece.headDirection)
            assertEquals(CellCoord(head.row - dr, head.col - dc), piece.cells[piece.cells.size - 2], "piece ending at $head")
        }
    }

    @Test
    fun `fillCoverage on an empty board covers every cell within the empty-cell tolerance`() {
        val result = fill(12, 10)
        assertEquals(12 * 10, result.pieces.sumOf { it.cells.size } + result.emptyCellCount)
        assertTrue(result.emptyCellCount <= ceil(12 * 10 * 0.03).toInt())
    }

    @Test
    fun `every filler piece is immediately removable given only earlier filler pieces`() {
        val removedSoFar = mutableSetOf<Pair<Int, Int>>()
        for (piece in fill(10, 10).pieces) {
            val head = piece.cells.last()
            val corridor = computeCorridor(head.row, head.col, piece.headDirection, 10, 10)
            assertTrue(corridor.all { (it.row to it.col) in removedSoFar }, "piece ending at $head is blocked")
            piece.cells.forEach { removedSoFar.add(it.row to it.col) }
        }
    }

    @Test
    fun `a higher border exit rate points more heads straight off the board`() {
        assertTrue(borderExitShare(ArrowEscapeFillParams(1.0, 0.0)) > borderExitShare(ArrowEscapeFillParams(0.05, 0.4)))
    }

    @Test
    fun `depth greed lengthens the removal order`() {
        assertTrue(depthRatio(ArrowEscapeFillParams(0.05, 0.7)) > depthRatio(ArrowEscapeFillParams(0.05, 0.0)))
    }

    @Test
    fun `a zero border exit rate still fills an empty board`() {
        val result = fill(10, 10, ArrowEscapeFillParams(0.0, 0.4))
        assertTrue(profileArrowEscapePuzzle(result.pieces, 10, 10, runs = 1).borderExitShare > 0.0)
    }
}
