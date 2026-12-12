package com.quietgrid.app.games.minesweeper

import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.minesweeper.MinesweeperGridShape
import com.quietgrid.engine.minesweeper.countMinesweeperPairSteps
import com.quietgrid.engine.minesweeper.minesweeperNeighbors
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.random.Random

data class MinesweeperSizeProfile(val id: String, val rows: Int, val cols: Int)

private val SIZE_PROFILES = mapOf(
    Difficulty.EASY to MinesweeperSizeProfile("easy-11x12", 12, 11),
    Difficulty.MEDIUM to MinesweeperSizeProfile("medium-11x14", 14, 11),
    Difficulty.HARD to MinesweeperSizeProfile("hard-11x16", 16, 11),
    Difficulty.EXPERT to MinesweeperSizeProfile("expert-11x18", 18, 11),
)

private val BETA_EXPERT_PROFILE = MinesweeperSizeProfile("expert-11x18-beta", 18, 11)

private enum class Distribution { CLUSTER_LIMITED, MOSTLY_UNIFORM, RANDOM, CLUSTERED }

private data class Config(
    val rows: Int,
    val cols: Int,
    val densityMin: Double,
    val densityMax: Double,
    val targetDensity: Double,
    val distribution: Distribution,
    val openingMinRatio: Double?,
    val openingMaxRatio: Double?,
    val retryLimit: Int,
    val minPairSteps: Int,
)

private data class DifficultyRules(
    val densityMin: Double,
    val densityMax: Double,
    val targetDensity: Double,
    val distribution: Distribution,
    val openingMinRatio: Double?,
    val openingMaxRatio: Double?,
    val retryLimit: Int,
    val minPairSteps: Int = 0,
)

private val DIFFICULTY_RULES = mapOf(
    Difficulty.EASY to DifficultyRules(0.10, 0.13, 0.12, Distribution.CLUSTER_LIMITED, 0.18, null, 500),
    Difficulty.MEDIUM to DifficultyRules(0.15, 0.18, 0.165, Distribution.MOSTLY_UNIFORM, 0.10, 0.18, 500),
    Difficulty.HARD to DifficultyRules(0.18, 0.22, 0.20, Distribution.RANDOM, 0.04, 0.10, 700),
    Difficulty.EXPERT to DifficultyRules(0.20, 0.25, 0.21, Distribution.CLUSTERED, 0.03, null, 500),
)

private val BETA_EXPERT_RULES = DifficultyRules(0.20, 0.25, 0.22, Distribution.CLUSTERED, 0.03, 0.10, 4000, minPairSteps = 10)

private fun rulesFor(difficulty: Difficulty, profileId: String): DifficultyRules =
    if (profileId == BETA_EXPERT_PROFILE.id) BETA_EXPERT_RULES else DIFFICULTY_RULES.getValue(difficulty)

private fun buildConfig(rules: DifficultyRules, rows: Int, cols: Int): Config {
    return Config(
        rows = rows,
        cols = cols,
        densityMin = rules.densityMin,
        densityMax = rules.densityMax,
        targetDensity = rules.targetDensity,
        distribution = rules.distribution,
        openingMinRatio = rules.openingMinRatio,
        openingMaxRatio = rules.openingMaxRatio,
        retryLimit = rules.retryLimit,
        minPairSteps = rules.minPairSteps,
    )
}

private fun getMineCount(config: Config): Int {
    val cellCount = config.rows * config.cols
    val minCount = ceil(cellCount * config.densityMin).toInt()
    val maxCount = floor(cellCount * config.densityMax).toInt()
    val targetCount = round(cellCount * config.targetDensity).toInt()
    return min(maxCount, max(minCount, targetCount))
}

fun createMinesweeperPuzzle(difficulty: Difficulty, betaGamesEnabled: Boolean = false): MinesweeperPuzzle {
    val profile = if (difficulty == Difficulty.EXPERT && betaGamesEnabled) BETA_EXPERT_PROFILE else SIZE_PROFILES.getValue(difficulty)
    val config = buildConfig(rulesFor(difficulty, profile.id), profile.rows, profile.cols)
    return MinesweeperPuzzle(
        difficulty = difficulty.key,
        profileId = profile.id,
        rows = profile.rows,
        cols = profile.cols,
        mines = getMineCount(config),
    )
}

fun createMinesweeperBoard(puzzle: MinesweeperPuzzle): MinesweeperBoard = MinesweeperBoard(
    rows = puzzle.rows,
    cols = puzzle.cols,
    mines = puzzle.mines,
    generated = false,
    status = MinesweeperStatus.PLAYING,
    cells = List(puzzle.rows) { List(puzzle.cols) { MinesweeperCell(isMine = false) } },
)

private class WorkingCell(var isMine: Boolean, var adjacentMines: Int = 0, var state: MinesweeperCellState = MinesweeperCellState.HIDDEN)
private class WorkingBoard(val rows: Int, val cols: Int, var mines: Int, var generated: Boolean, val cells: Array<Array<WorkingCell>>, var status: MinesweeperStatus)

private fun MinesweeperBoard.toWorking(): WorkingBoard = WorkingBoard(
    rows, cols, mines, generated,
    Array(rows) { r -> Array(cols) { c -> cells[r][c].let { WorkingCell(it.isMine, it.adjacentMines, it.state) } } },
    status,
)

private fun WorkingBoard.toImmutable(): MinesweeperBoard = MinesweeperBoard(
    rows, cols, mines, generated,
    (0 until rows).map { r -> (0 until cols).map { c -> cells[r][c].let { MinesweeperCell(it.isMine, it.adjacentMines, it.state) } } },
    status,
)

private fun WorkingBoard.deepCopy(): WorkingBoard = WorkingBoard(
    rows, cols, mines, generated,
    Array(rows) { r -> Array(cols) { c -> cells[r][c].let { WorkingCell(it.isMine, it.adjacentMines, it.state) } } },
    status,
)

private fun isInBounds(board: WorkingBoard, row: Int, col: Int): Boolean =
    row in 0 until board.rows && col in 0 until board.cols

private fun neighborCoords(board: WorkingBoard, row: Int, col: Int): List<Pair<Int, Int>> {
    val result = mutableListOf<Pair<Int, Int>>()
    for (rOff in -1..1) {
        for (cOff in -1..1) {
            if (rOff == 0 && cOff == 0) continue
            val nr = row + rOff
            val nc = col + cOff
            if (isInBounds(board, nr, nc)) result.add(nr to nc)
        }
    }
    return result
}

private fun countAdjacentMines(board: WorkingBoard, row: Int, col: Int): Int =
    neighborCoords(board, row, col).count { (r, c) -> board.cells[r][c].isMine }

private fun revealAllMines(board: WorkingBoard) {
    for (row in board.cells) for (cell in row) if (cell.isMine) cell.state = MinesweeperCellState.REVEALED
}

private fun computeStatus(board: WorkingBoard): MinesweeperStatus {
    for (row in board.cells) {
        for (cell in row) {
            if (!cell.isMine && cell.state != MinesweeperCellState.REVEALED) return MinesweeperStatus.PLAYING
        }
    }
    return MinesweeperStatus.WON
}

private fun revealSafeArea(board: WorkingBoard, startRow: Int, startCol: Int) {
    val queue = ArrayDeque<Pair<Int, Int>>()
    queue.add(startRow to startCol)
    val seen = mutableSetOf<Pair<Int, Int>>()

    while (queue.isNotEmpty()) {
        val (row, col) = queue.removeFirst()
        if (!seen.add(row to col)) continue

        val cell = board.cells[row][col]
        if (cell.state == MinesweeperCellState.FLAGGED || cell.state == MinesweeperCellState.REVEALED || cell.isMine) continue

        cell.state = MinesweeperCellState.REVEALED
        if (cell.adjacentMines != 0) continue

        for ((nr, nc) in neighborCoords(board, row, col)) {
            val neighbor = board.cells[nr][nc]
            if (!neighbor.isMine && neighbor.state != MinesweeperCellState.REVEALED) queue.add(nr to nc)
        }
    }
}

private fun countAdjacentMinePairs(mines: BooleanArray, neighbors: Array<IntArray>): Int =
    mines.indices.sumOf { cell -> if (mines[cell]) neighbors[cell].count { it > cell && mines[it] } else 0 }

private fun getMaxWindowMineCount(mines: BooleanArray, rows: Int, cols: Int, windowRows: Int, windowCols: Int): Int {
    var maxCount = 0
    for (row in 0..(rows - windowRows)) {
        for (col in 0..(cols - windowCols)) {
            var count = 0
            for (rOff in 0 until windowRows) {
                for (cOff in 0 until windowCols) {
                    if (mines[(row + rOff) * cols + col + cOff]) count++
                }
            }
            maxCount = max(maxCount, count)
        }
    }
    return maxCount
}

private fun dealMines(candidates: IntArray, mineCount: Int, cellCount: Int, random: Random): BooleanArray {
    val positions = candidates.copyOf()
    for (i in positions.size - 1 downTo 1) {
        val j = (0..i).random(random)
        val tmp = positions[i]; positions[i] = positions[j]; positions[j] = tmp
    }
    val mines = BooleanArray(cellCount)
    for (i in 0 until mineCount) mines[positions[i]] = true
    return mines
}

private fun createResolvedBoard(config: Config, mines: BooleanArray, mineCount: Int): WorkingBoard {
    val board = WorkingBoard(
        rows = config.rows,
        cols = config.cols,
        mines = mineCount,
        generated = true,
        status = MinesweeperStatus.PLAYING,
        cells = Array(config.rows) { r -> Array(config.cols) { c -> WorkingCell(isMine = mines[r * config.cols + c]) } },
    )
    for (row in 0 until board.rows) {
        for (col in 0 until board.cols) {
            val cell = board.cells[row][col]
            if (!cell.isMine) cell.adjacentMines = countAdjacentMines(board, row, col)
        }
    }
    return board
}

private fun meetsDistributionRules(mines: BooleanArray, neighbors: Array<IntArray>, config: Config, mineCount: Int): Boolean {
    if (config.distribution == Distribution.RANDOM || config.distribution == Distribution.CLUSTERED) return true

    val adjacentPairs = countAdjacentMinePairs(mines, neighbors)
    val maxWindowCount = getMaxWindowMineCount(mines, config.rows, config.cols, 3, 3)

    return if (config.distribution == Distribution.CLUSTER_LIMITED) {
        adjacentPairs <= floor(mineCount * 0.7).toInt() && maxWindowCount <= 3
    } else {
        adjacentPairs <= floor(mineCount * 1.2).toInt() && maxWindowCount <= 4
    }
}

private class Opening(val size: Int, val frontier: Int)

private fun openingFrom(mines: BooleanArray, neighbors: Array<IntArray>, start: Int): Opening {
    val opened = BooleanArray(mines.size)
    val stack = ArrayDeque<Int>()
    stack.add(start)
    var size = 0
    while (stack.isNotEmpty()) {
        val cell = stack.removeLast()
        if (opened[cell] || mines[cell]) continue
        opened[cell] = true
        size++
        if (neighbors[cell].none { mines[it] }) neighbors[cell].forEach(stack::add)
    }
    val frontier = mines.indices.count { cell ->
        opened[cell] && neighbors[cell].any { mines[it] } && neighbors[cell].any { !opened[it] }
    }
    return Opening(size, frontier)
}

private fun meetsOpeningRules(opening: Opening, config: Config): Boolean {
    val cellCount = config.rows * config.cols
    val min = config.openingMinRatio?.let { floor(cellCount * it).toInt() }
    val max = config.openingMaxRatio?.let { ceil(cellCount * it).toInt() }

    if (min != null && opening.size < min) return false
    if (max != null && opening.size > max) return false
    if (config.distribution == Distribution.CLUSTERED && opening.frontier < 3) return false
    return true
}

private fun WorkingBoard.keepFlagsFrom(previous: WorkingBoard): WorkingBoard {
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            if (previous.cells[row][col].state == MinesweeperCellState.FLAGGED) cells[row][col].state = MinesweeperCellState.FLAGGED
        }
    }
    return this
}

private fun finalizeGeneratedBoard(board: WorkingBoard, puzzle: MinesweeperPuzzle, row: Int, col: Int, random: Random): WorkingBoard {
    if (board.generated) return board

    val difficulty = Difficulty.fromKey(puzzle.difficulty)
    val config = buildConfig(rulesFor(difficulty, puzzle.profileId), board.rows, board.cols)
    val mineCount = board.mines
    val cellCount = board.rows * board.cols
    val neighbors = Array(cellCount) { minesweeperNeighbors(board.rows, board.cols, it, MinesweeperGridShape.SQUARE) }
    val start = row * board.cols + col
    val protectedCells = neighbors[start].toSet() + start
    val candidates = (0 until cellCount).filter { it !in protectedCells }.toIntArray()
    var bestBelowFloor: BooleanArray? = null
    var bestBelowFloorSteps = -1

    repeat(config.retryLimit) {
        val mines = dealMines(candidates, mineCount, cellCount, random)

        if (!meetsDistributionRules(mines, neighbors, config, mineCount)) return@repeat
        if (!meetsOpeningRules(openingFrom(mines, neighbors, start), config)) return@repeat
        val pairSteps = countMinesweeperPairSteps(board.rows, board.cols, mines, start) ?: return@repeat
        if (pairSteps >= config.minPairSteps) return createResolvedBoard(config, mines, mineCount).keepFlagsFrom(board)

        if (pairSteps > bestBelowFloorSteps) {
            bestBelowFloor = mines
            bestBelowFloorSteps = pairSteps
        }
    }

    bestBelowFloor?.let { return createResolvedBoard(config, it, mineCount).keepFlagsFrom(board) }
    error("Unable to generate ${puzzle.difficulty} Minesweeper board within retry limit.")
}

fun revealMinesweeperCell(
    board: MinesweeperBoard,
    puzzle: MinesweeperPuzzle,
    row: Int,
    col: Int,
    random: Random = Random.Default,
): MinesweeperBoard {
    if (!(row in 0 until board.rows && col in 0 until board.cols) || board.status != MinesweeperStatus.PLAYING) return board
    if (board.cells[row][col].state == MinesweeperCellState.FLAGGED) return board

    var working = board.toWorking()
    if (!working.generated) working = finalizeGeneratedBoard(working, puzzle, row, col, random)

    val currentCell = working.cells[row][col]
    if (currentCell.state == MinesweeperCellState.REVEALED) return chordMinesweeperCell(board, row, col)

    val next = working.deepCopy()
    val cell = next.cells[row][col]

    if (cell.isMine) {
        cell.state = MinesweeperCellState.REVEALED
        revealAllMines(next)
        next.status = MinesweeperStatus.LOST
        return next.toImmutable()
    }

    revealSafeArea(next, row, col)
    next.status = computeStatus(next)
    return next.toImmutable()
}

fun chordMinesweeperCell(board: MinesweeperBoard, row: Int, col: Int): MinesweeperBoard {
    if (!(row in 0 until board.rows && col in 0 until board.cols) || board.status != MinesweeperStatus.PLAYING) return board
    if (!board.generated) return board
    val target = board.cells[row][col]
    if (target.state != MinesweeperCellState.REVEALED || target.isMine || target.adjacentMines == 0) return board

    val next = board.toWorking()
    val neighbors = neighborCoords(next, row, col)
    val flagged = neighbors.count { (r, c) -> next.cells[r][c].state == MinesweeperCellState.FLAGGED }
    val hidden = neighbors.filter { (r, c) -> next.cells[r][c].state == MinesweeperCellState.HIDDEN }
    if (flagged != target.adjacentMines || hidden.isEmpty()) return board

    if (hidden.any { (r, c) -> next.cells[r][c].isMine }) {
        revealAllMines(next)
        next.status = MinesweeperStatus.LOST
        return next.toImmutable()
    }

    for ((r, c) in hidden) revealSafeArea(next, r, c)
    next.status = computeStatus(next)
    return next.toImmutable()
}

fun toggleMinesweeperFlag(board: MinesweeperBoard, row: Int, col: Int): MinesweeperBoard {
    if (!(row in 0 until board.rows && col in 0 until board.cols) || board.status != MinesweeperStatus.PLAYING) return board

    val cell = board.cells[row][col]
    if (cell.state == MinesweeperCellState.REVEALED) return board

    val nextState = if (cell.state == MinesweeperCellState.FLAGGED) MinesweeperCellState.HIDDEN else MinesweeperCellState.FLAGGED
    val newCells = board.cells.mapIndexed { r, rowCells ->
        rowCells.mapIndexed { c, c0 -> if (r == row && c == col) c0.copy(state = nextState) else c0 }
    }
    return board.copy(cells = newCells)
}

fun countFlaggedMinesweeperCells(board: MinesweeperBoard): Int =
    board.cells.sumOf { row -> row.count { it.state == MinesweeperCellState.FLAGGED } }
