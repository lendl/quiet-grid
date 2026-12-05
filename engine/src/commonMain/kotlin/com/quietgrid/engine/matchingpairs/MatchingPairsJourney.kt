package com.quietgrid.engine.matchingpairs

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.journey.GridTransform
import com.quietgrid.engine.journey.gridTransformsFor
import com.quietgrid.engine.journey.mapCell
import com.quietgrid.engine.journey.outputSize

private const val TIER_WEIGHT = 1_000_000L
private const val PAIR_WEIGHT = 1_000L

fun matchingPairsLookAlike(a: MatchingPairsFace, b: MatchingPairsFace): Boolean {
    val leftIcon = a.icon
    val rightIcon = b.icon
    if (leftIcon != null && rightIcon != null) {
        val category = matchingPairsIconCategory(leftIcon)
        return category != null && category == matchingPairsIconCategory(rightIcon)
    }
    val left = a.pattern ?: return false
    val right = b.pattern ?: return false
    if (left.color != right.color) return false
    val leftMarks = left.marks.toSet()
    val rightMarks = right.marks.toSet()
    val onlyLeft = (leftMarks - rightMarks).size
    val onlyRight = (rightMarks - leftMarks).size
    return onlyLeft <= 1 && onlyRight <= 1 && onlyLeft + onlyRight >= 1
}

fun matchingPairsLookAlikePairs(entry: MatchingPairsPuzzleEntry): Int =
    entry.faces.indices.sumOf { i -> (i + 1 until entry.faces.size).count { j -> matchingPairsLookAlike(entry.faces[i], entry.faces[j]) } }

fun matchingPairsRawScore(entry: MatchingPairsPuzzleEntry): Long {
    val tierRank = Difficulty.entries.indexOfFirst { it.key == entry.difficulty }
    return tierRank * TIER_WEIGHT + entry.pairCount * PAIR_WEIGHT + matchingPairsLookAlikePairs(entry)
}

fun matchingPairsReplayCandidates(entry: MatchingPairsPuzzleEntry): List<GridTransform> = gridTransformsFor(entry.rows, entry.cols)

fun MatchingPairsPuzzleEntry.transformed(t: GridTransform): MatchingPairsPuzzleEntry {
    val (outRows, outCols) = t.outputSize(rows, cols)
    val moved = MutableList(layout.size) { 0 }
    layout.forEachIndexed { position, face ->
        val (row, col) = t.mapCell(position / cols, position % cols, rows, cols)
        moved[row * outCols + col] = face
    }
    return copy(rows = outRows, cols = outCols, layout = moved)
}
