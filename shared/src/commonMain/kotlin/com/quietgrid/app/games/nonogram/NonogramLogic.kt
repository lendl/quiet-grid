package com.quietgrid.app.games.nonogram

import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.nonogram.NonogramCellValue
import com.quietgrid.engine.nonogram.NonogramGrid
import com.quietgrid.engine.nonogram.NonogramLine
import com.quietgrid.engine.nonogram.NonogramLineConflict
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import com.quietgrid.engine.nonogram.buildNonogramClues
import com.quietgrid.engine.nonogram.isNonogramLineComplete
import com.quietgrid.engine.nonogram.nonogramClueProgress
import com.quietgrid.engine.nonogram.nonogramLineConflict
import kotlin.math.max

private const val MAX_SCORE = 10_000
private const val MIN_SCORE = 1_000
private const val MAX_UNDO_HISTORY = 50

private fun buildClueSet(solution: List<List<Boolean>>): Pair<List<List<Int>>, List<List<Int>>> {
    val rowClues = solution.map { buildNonogramClues(it) }
    val cols = solution.firstOrNull()?.size ?: 0
    val colClues = (0 until cols).map { c -> buildNonogramClues(solution.map { it[c] }) }
    return rowClues to colClues
}

fun buildNonogramPuzzle(entry: NonogramPuzzleEntry): NonogramPuzzle {
    val (rowClues, colClues) = buildClueSet(entry.solution)
    return NonogramPuzzle(
        id = entry.id,
        difficulty = entry.difficulty,
        rows = entry.rows,
        cols = entry.cols,
        rowClues = rowClues,
        colClues = colClues,
    )
}

fun createNonogramSession(entry: NonogramPuzzleEntry): NonogramSession = NonogramSession(
    puzzle = buildNonogramPuzzle(entry),
    board = List(entry.rows) { List(entry.cols) { null } },
    solution = entry.solution,
)

private fun autoFillCompletedLines(board: List<MutableList<NonogramCellValue>>, puzzle: NonogramPuzzle) {
    puzzle.rowClues.forEachIndexed { rowIndex, clues ->
        val cells = board[rowIndex]
        if (isNonogramLineComplete(cells, clues)) {
            for (c in cells.indices) if (cells[c] == null) cells[c] = 0
        }
    }
    puzzle.colClues.forEachIndexed { colIndex, clues ->
        val cells = board.map { it[colIndex] }
        if (isNonogramLineComplete(cells, clues)) {
            for (r in board.indices) if (board[r][colIndex] == null) board[r][colIndex] = 0
        }
    }
}

private fun cycleForMode(value: NonogramCellValue, mode: NonogramInputMode): NonogramCellValue = when (mode) {
    NonogramInputMode.FILL -> if (value == 1) null else 1
    NonogramInputMode.CROSS -> if (value == 0) null else 0
}

fun applyNonogramTap(session: NonogramSession, row: Int, col: Int, mode: NonogramInputMode): NonogramSession? {
    val current = session.board[row][col]
    val next = cycleForMode(current, mode)
    if (next == current) return null

    val board = session.board.map { it.toMutableList() }.toMutableList()
    board[row][col] = next
    autoFillCompletedLines(board, session.puzzle)
    return session.copy(board = board)
}

fun applyNonogramPaint(session: NonogramSession, cells: List<Pair<Int, Int>>, value: Int): NonogramSession? {
    val board = session.board.map { it.toMutableList() }.toMutableList()
    var changed = false
    for ((row, col) in cells.distinct()) {
        if (board[row][col] == null) {
            board[row][col] = value
            changed = true
        }
    }
    if (!changed) return null
    autoFillCompletedLines(board, session.puzzle)
    return session.copy(board = board)
}

fun nonogramLineValues(board: NonogramGrid, line: NonogramLine): List<NonogramCellValue> =
    if (line.isRow) board[line.index] else board.map { it[line.index] }

fun NonogramPuzzle.cluesOf(line: NonogramLine): List<Int> = if (line.isRow) rowClues[line.index] else colClues[line.index]

fun updateNonogramClueProgress(previous: NonogramClueProgress?, puzzle: NonogramPuzzle, board: NonogramGrid): NonogramClueProgress {
    val base = previous?.takeIf { it.puzzle == puzzle }
    if (base != null && base.board === board) return base
    val rows = puzzle.rowClues.indices.map { r ->
        if (base != null && base.board[r] == board[r]) base.rows[r] else nonogramClueProgress(board[r], puzzle.rowClues[r])
    }
    val cols = puzzle.colClues.indices.map { c ->
        val column = board.map { it[c] }
        if (base != null && base.board.map { it[c] } == column) base.cols[c] else nonogramClueProgress(column, puzzle.colClues[c])
    }
    return NonogramClueProgress(puzzle, board, rows, cols)
}

class NonogramClueProgressCache {
    private var last: NonogramClueProgress? = null

    fun progressFor(session: NonogramSession): NonogramClueProgress =
        updateNonogramClueProgress(last, session.puzzle, session.board).also { last = it }
}

fun nonogramMistakeNotice(before: NonogramClueProgress, after: NonogramClueProgress): NonogramMistakeNotice? {
    val line = (after.wrongLines - before.wrongLines).minWithOrNull(compareBy({ !it.isRow }, { it.index })) ?: return null
    val conflict = nonogramLineConflict(nonogramLineValues(after.board, line), after.puzzle.cluesOf(line)) ?: NonogramLineConflict.NO_FIT
    return NonogramMistakeNotice(line, conflict)
}

class NonogramUndoHistory(private val limit: Int = MAX_UNDO_HISTORY) {
    private val snapshots = ArrayDeque<NonogramSession>()

    val isNotEmpty: Boolean get() = snapshots.isNotEmpty()

    fun push(snapshot: NonogramSession) {
        snapshots.addLast(snapshot)
        if (snapshots.size > limit) snapshots.removeFirst()
    }

    fun pop(): NonogramSession? = snapshots.removeLastOrNull()

    fun clear() = snapshots.clear()
}

fun isNonogramSolved(board: NonogramGrid, solution: List<List<Boolean>>): Boolean =
    board.indices.all { r -> board[r].indices.all { c -> if (solution[r][c]) board[r][c] == 1 else board[r][c] != 1 } }

fun nonogramSessionOf(persisted: NonogramPersistedSession): NonogramSession {
    val entry = persisted.entry
    require(persisted.board.size == entry.rows * entry.cols)
    return NonogramSession(
        puzzle = buildNonogramPuzzle(entry),
        board = persisted.board.chunked(entry.cols),
        solution = entry.solution,
        hintsUsed = persisted.hintsUsed,
        inputMode = persisted.inputMode,
    )
}

fun withoutWrongNonogramCells(board: NonogramGrid, solution: List<List<Boolean>>): NonogramGrid =
    board.mapIndexed { r, row ->
        row.mapIndexed { c, value -> value?.takeIf { (it == 1) == solution[r][c] } }
    }

fun applyNonogramHint(board: NonogramGrid, hint: NonogramNextMoveHint): NonogramGrid {
    val targets = hint.targetCells.associate { (row, col, value) -> (row to col) to value }
    return board.mapIndexed { r, row -> row.mapIndexed { c, value -> targets[r to c] ?: value } }
}

fun nonogramHasMeaningfulProgress(session: NonogramSession): Boolean =
    session.board.any { row -> row.any { it != null } }

fun nonogramScore(elapsedSeconds: Int): Int = max(MIN_SCORE, MAX_SCORE - elapsedSeconds * 10)
