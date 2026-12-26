package com.quietgrid.app.games.nonogram

import com.quietgrid.engine.nonogram.NonogramDeduction
import com.quietgrid.engine.nonogram.NonogramLine
import com.quietgrid.engine.nonogram.NonogramWhatIf
import com.quietgrid.engine.nonogram.NonogramWhatIfLink

sealed interface NonogramWhatIfFrame {
    data class Suppose(val tried: NonogramDeduction) : NonogramWhatIfFrame
    data class Forced(val link: NonogramWhatIfLink, val isFirst: Boolean) : NonogramWhatIfFrame
    data class Stuck(val broken: NonogramLine) : NonogramWhatIfFrame
    data class Conclusion(val target: NonogramDeduction) : NonogramWhatIfFrame
}

data class NonogramHintHighlight(
    val evidenceCells: Set<Pair<Int, Int>> = emptySet(),
    val targetCells: Map<Pair<Int, Int>, Int> = emptyMap(),
    val ghostCells: Map<Pair<Int, Int>, Int> = emptyMap(),
)

private val NonogramNextMoveHint.whatIf: NonogramWhatIf?
    get() = (this as? NonogramContradictionHint)?.whatIf

private fun List<NonogramDeduction>.byCell(): Map<Pair<Int, Int>, Int> = associate { (it.row to it.col) to it.value }

fun nonogramWhatIfFrameCount(hint: NonogramNextMoveHint): Int = hint.whatIf?.let { it.links.size + 3 } ?: 0

fun nonogramWhatIfFrame(hint: NonogramNextMoveHint, frame: Int): NonogramWhatIfFrame? {
    val whatIf = hint.whatIf ?: return null
    val links = whatIf.links
    val tried = whatIf.tried
    return when {
        frame <= 0 -> NonogramWhatIfFrame.Suppose(tried)
        frame <= links.size -> NonogramWhatIfFrame.Forced(links[frame - 1], isFirst = frame == 1)
        frame == links.size + 1 -> NonogramWhatIfFrame.Stuck(whatIf.broken)
        else -> NonogramWhatIfFrame.Conclusion(NonogramDeduction(tried.row, tried.col, 1 - tried.value))
    }
}

fun nonogramHintHighlight(hint: NonogramNextMoveHint): NonogramHintHighlight = NonogramHintHighlight(
    evidenceCells = hint.evidenceCells.toSet(),
    targetCells = hint.targetCells.associate { (row, col, value) -> (row to col) to value },
)

fun nonogramWhatIfFrameHighlight(puzzle: NonogramPuzzle, hint: NonogramNextMoveHint, frame: Int): NonogramHintHighlight {
    val whatIf = hint.whatIf ?: return nonogramHintHighlight(hint)
    fun guessedUpTo(linkCount: Int) = (listOf(whatIf.tried) + whatIf.links.take(linkCount).flatMap { it.cells }).byCell()
    return when (val shown = nonogramWhatIfFrame(hint, frame)) {
        is NonogramWhatIfFrame.Suppose -> NonogramHintHighlight(
            evidenceCells = (nonogramLineCells(puzzle, NonogramLine(true, shown.tried.row)) + nonogramLineCells(puzzle, NonogramLine(false, shown.tried.col))).toSet(),
            targetCells = listOf(shown.tried).byCell(),
            ghostCells = guessedUpTo(0),
        )
        is NonogramWhatIfFrame.Forced -> NonogramHintHighlight(
            evidenceCells = nonogramLineCells(puzzle, shown.link.line).toSet(),
            targetCells = shown.link.cells.byCell(),
            ghostCells = guessedUpTo(frame),
        )
        is NonogramWhatIfFrame.Stuck -> NonogramHintHighlight(
            evidenceCells = nonogramLineCells(puzzle, shown.broken).toSet(),
            ghostCells = guessedUpTo(whatIf.links.size),
        )
        is NonogramWhatIfFrame.Conclusion -> NonogramHintHighlight(targetCells = listOf(shown.target).byCell())
        null -> nonogramHintHighlight(hint)
    }
}
