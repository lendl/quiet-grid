package com.quietgrid.app.games.nonogram

import com.quietgrid.engine.nonogram.NonogramDeduction
import com.quietgrid.engine.nonogram.NonogramGrid
import com.quietgrid.engine.nonogram.NonogramLine
import com.quietgrid.engine.nonogram.NonogramStep
import com.quietgrid.engine.nonogram.NonogramTechnique
import com.quietgrid.engine.nonogram.NonogramWhatIf
import com.quietgrid.engine.nonogram.findInvalidNonogramLine
import com.quietgrid.engine.nonogram.findNonogramStep
import com.quietgrid.engine.nonogram.isNonogramLineComplete
import com.quietgrid.engine.nonogram.traceNonogramWhatIf
import kotlin.random.Random

data class NonogramNextMoveTarget(val row: Int, val col: Int, val value: Int)

sealed interface NonogramNextMoveHint {
    val evidenceCells: List<Pair<Int, Int>>
    val targetCells: List<NonogramNextMoveTarget>
    val lineOrientation: String
    val lineIndex: Int
}

data class NonogramInvalidBoardHint(
    override val evidenceCells: List<Pair<Int, Int>>,
    override val lineOrientation: String,
    override val lineIndex: Int,
) : NonogramNextMoveHint {
    override val targetCells = emptyList<NonogramNextMoveTarget>()
}

enum class NonogramHintKind { OVERLAP_FILL, FORCED_EMPTY, COMPLETE_LINE }

data class NonogramProgressHint(
    val kind: NonogramHintKind,
    val targetCount: Int,
    override val evidenceCells: List<Pair<Int, Int>>,
    override val targetCells: List<NonogramNextMoveTarget>,
    override val lineOrientation: String,
    override val lineIndex: Int,
) : NonogramNextMoveHint

data class NonogramContradictionHint(
    val value: Int,
    override val evidenceCells: List<Pair<Int, Int>>,
    override val targetCells: List<NonogramNextMoveTarget>,
    override val lineOrientation: String,
    override val lineIndex: Int,
    val whatIf: NonogramWhatIf? = null,
) : NonogramNextMoveHint

data class NonogramRevealFromSolution(
    val row: Int,
    val col: Int,
    val value: Int,
    override val targetCells: List<NonogramNextMoveTarget>,
    override val lineOrientation: String,
    override val lineIndex: Int,
) : NonogramNextMoveHint {
    override val evidenceCells = emptyList<Pair<Int, Int>>()
}

private fun NonogramLine.orientation(): String = if (isRow) "row" else "col"

fun nonogramLineCells(puzzle: NonogramPuzzle, line: NonogramLine): List<Pair<Int, Int>> =
    if (line.isRow) (0 until puzzle.cols).map { line.index to it } else (0 until puzzle.rows).map { it to line.index }

private fun hintFor(step: NonogramStep, puzzle: NonogramPuzzle, board: NonogramGrid, explainWhatIf: Boolean): NonogramNextMoveHint {
    val evidence = nonogramLineCells(puzzle, step.line)
    val orientation = step.line.orientation()
    if (step.technique == NonogramTechnique.CONTRADICTION) {
        val target = step.deductions.single()
        val guess = NonogramDeduction(target.row, target.col, 1 - target.value)
        return NonogramContradictionHint(
            value = target.value,
            evidenceCells = evidence,
            targetCells = listOf(NonogramNextMoveTarget(target.row, target.col, target.value)),
            lineOrientation = orientation,
            lineIndex = step.line.index,
            whatIf = if (explainWhatIf) traceNonogramWhatIf(board, puzzle.rowClues, puzzle.colClues, guess) else null,
        )
    }
    val fills = step.deductions.filter { it.value == 1 }
    val targets = fills.ifEmpty { step.deductions }.map { NonogramNextMoveTarget(it.row, it.col, it.value) }
    val clue = if (step.line.isRow) puzzle.rowClues[step.line.index] else puzzle.colClues[step.line.index]
    val kind = when {
        fills.isNotEmpty() -> NonogramHintKind.OVERLAP_FILL
        isNonogramLineComplete(evidence.map { (r, c) -> board[r][c] }, clue) -> NonogramHintKind.COMPLETE_LINE
        else -> NonogramHintKind.FORCED_EMPTY
    }
    return NonogramProgressHint(kind, targets.size, evidence, targets, orientation, step.line.index)
}

private fun revealFromSolution(board: NonogramGrid, solution: List<List<Boolean>>, random: Random): NonogramRevealFromSolution? {
    val openCells = board.indices.flatMap { row -> board[row].indices.filter { col -> board[row][col] == null }.map { col -> row to col } }
    if (openCells.isEmpty()) return null
    val (row, col) = openCells.random(random)
    val value = if (solution[row][col]) 1 else 0
    return NonogramRevealFromSolution(row, col, value, listOf(NonogramNextMoveTarget(row, col, value)), "row", row)
}

fun getNonogramNextMoveHint(
    puzzle: NonogramPuzzle,
    board: NonogramGrid,
    solution: List<List<Boolean>>,
    random: Random = Random.Default,
    explainWhatIf: Boolean = false,
): NonogramNextMoveHint? {
    findInvalidNonogramLine(board, puzzle.rowClues, puzzle.colClues)?.let { line ->
        return NonogramInvalidBoardHint(nonogramLineCells(puzzle, line), line.orientation(), line.index)
    }
    findNonogramStep(board, puzzle.rowClues, puzzle.colClues)?.let { return hintFor(it, puzzle, board, explainWhatIf) }
    return revealFromSolution(board, solution, random)
}
