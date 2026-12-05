package com.quietgrid.engine.matchingpairs

import com.quietgrid.engine.core.Difficulty
import kotlinx.serialization.Serializable

const val MATCHINGPAIRS_PATTERN_SIDE = 3
const val MATCHINGPAIRS_PATTERN_CELLS = MATCHINGPAIRS_PATTERN_SIDE * MATCHINGPAIRS_PATTERN_SIDE
const val MATCHINGPAIRS_PATTERN_COLORS = 6

enum class MatchingPairsShape { DOT, SQUARE, TRIANGLE, DIAMOND }

@Serializable
data class MatchingPairsMark(val cell: Int, val shape: MatchingPairsShape)

@Serializable
data class MatchingPairsPattern(val color: Int, val marks: List<MatchingPairsMark>)

@Serializable
data class MatchingPairsFace(val icon: String? = null, val pattern: MatchingPairsPattern? = null)

@Serializable
data class MatchingPairsPuzzleEntry(
    val id: String,
    val difficulty: String,
    val rows: Int,
    val cols: Int,
    val faces: List<MatchingPairsFace>,
    val layout: List<Int>,
    val rating: Int? = null,
) {
    val pairCount: Int get() = faces.size
}

data class MatchingPairsBoardShape(val rows: Int, val cols: Int)

val MATCHINGPAIRS_PAIR_COUNTS: Map<Difficulty, List<Int>> = mapOf(
    Difficulty.EASY to listOf(8, 10),
    Difficulty.MEDIUM to listOf(10, 12),
    Difficulty.HARD to listOf(12, 15),
    Difficulty.EXPERT to listOf(15, 18),
)

private val BOARD_SHAPES = mapOf(
    8 to MatchingPairsBoardShape(rows = 4, cols = 4),
    10 to MatchingPairsBoardShape(rows = 5, cols = 4),
    12 to MatchingPairsBoardShape(rows = 6, cols = 4),
    15 to MatchingPairsBoardShape(rows = 6, cols = 5),
    18 to MatchingPairsBoardShape(rows = 6, cols = 6),
)

fun matchingPairsBoardShapeOrNull(pairs: Int): MatchingPairsBoardShape? = BOARD_SHAPES[pairs]

fun matchingPairsBoardShape(pairs: Int): MatchingPairsBoardShape =
    matchingPairsBoardShapeOrNull(pairs) ?: throw IllegalArgumentException("No board shape for $pairs pairs")

fun MatchingPairsPattern.shapeKey(): List<MatchingPairsMark> = marks.sortedBy { it.cell }
