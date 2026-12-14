package com.quietgrid.engine.minesweeper

private val SINGLE_CLUES = setOf(MinesweeperTechnique.CLUE_COUNT)
private val MINES_LEFT = setOf(MinesweeperTechnique.MINE_COUNT)

private class MinesweeperReplay(rows: Int, cols: Int, private val mines: BooleanArray, shape: MinesweeperGridShape) {
    val state = MinesweeperSolverState(rows, cols, mines.count { it }, shape)
    private val numbers = IntArray(state.size) { cell -> state.neighbors[cell].count { mines[it] } }
    private val stack = ArrayDeque<Int>()
    val solved get() = state.openCount == state.size - state.totalMines

    fun reveal(cell: Int) {
        stack.add(cell)
        while (stack.isNotEmpty()) {
            val next = stack.removeLast()
            if (!state.isUnknown(next) || mines[next]) continue
            state.open(next, numbers[next])
            if (numbers[next] == 0) state.neighbors[next].forEach(stack::add)
        }
    }

    fun apply(deductions: List<MinesweeperDeduction>): Boolean {
        for (deduction in deductions) {
            if (deduction.safe.any { mines[it] } || deduction.mines.any { !mines[it] }) return false
            deduction.mines.forEach(state::markMine)
            deduction.safe.forEach(::reveal)
        }
        return true
    }
}

fun isMinesweeperSolvableWithoutGuessing(
    rows: Int,
    cols: Int,
    mines: BooleanArray,
    start: Int,
    shape: MinesweeperGridShape = MinesweeperGridShape.SQUARE,
): Boolean {
    if (mines[start]) return false
    val replay = MinesweeperReplay(rows, cols, mines, shape)
    replay.reveal(start)
    while (!replay.solved) {
        val deductions = nextMinesweeperDeductions(replay.state)
        if (deductions.isEmpty() || !replay.apply(deductions)) return false
    }
    return true
}

fun countMinesweeperPairSteps(
    rows: Int,
    cols: Int,
    mines: BooleanArray,
    start: Int,
    shape: MinesweeperGridShape = MinesweeperGridShape.SQUARE,
): Int? {
    if (mines[start]) return null
    val replay = MinesweeperReplay(rows, cols, mines, shape)
    replay.reveal(start)
    var pairSteps = 0
    while (!replay.solved) {
        var step = nextMinesweeperDeductions(replay.state, SINGLE_CLUES)
        if (step.isEmpty()) {
            step = listOfNotNull(firstCluePairDeduction(replay.state))
            if (step.isNotEmpty()) pairSteps++
        }
        if (step.isEmpty()) step = nextMinesweeperDeductions(replay.state, MINES_LEFT)
        if (step.isEmpty() || !replay.apply(step)) return null
    }
    return pairSteps
}

fun findMinesweeperSafeDeduction(
    rows: Int,
    cols: Int,
    totalMines: Int,
    view: IntArray,
    shape: MinesweeperGridShape = MinesweeperGridShape.SQUARE,
): MinesweeperDeduction? {
    val state = MinesweeperSolverState(rows, cols, totalMines, shape)
    for (cell in view.indices) if (view[cell] != MINESWEEPER_HIDDEN) state.open(cell, view[cell])
    while (true) {
        val deductions = nextMinesweeperDeductions(state)
        if (deductions.isEmpty()) return null
        deductions.firstOrNull { it.safe.isNotEmpty() }?.let { return it }
        for (deduction in deductions) deduction.mines.forEach(state::markMine)
    }
}

data class MinesweeperHintStep(
    val deduction: MinesweeperDeduction,
    val knownMines: List<Int>,
) {
    val flagsMines: Boolean get() = deduction.safe.isEmpty()
}

fun findMinesweeperHintStep(
    rows: Int,
    cols: Int,
    totalMines: Int,
    view: IntArray,
    flagged: Set<Int>,
    shape: MinesweeperGridShape = MinesweeperGridShape.SQUARE,
): MinesweeperHintStep? {
    val state = MinesweeperSolverState(rows, cols, totalMines, shape)
    for (cell in view.indices) if (view[cell] != MINESWEEPER_HIDDEN) state.open(cell, view[cell])
    val producedBy = HashMap<Int, MinesweeperHintStep>()

    fun reliedOn(deduction: MinesweeperDeduction): List<Int> =
        if (deduction.clues.isEmpty()) (0 until state.size).filter(state::isMine)
        else deduction.clues.flatMap { clue -> state.neighbors[clue].filter(state::isMine) }.distinct().sorted()

    fun unflagged(step: MinesweeperHintStep) = step.knownMines.firstOrNull { it !in flagged }

    fun firstVisibleStep(step: MinesweeperHintStep): MinesweeperHintStep {
        var current = step
        while (true) current = producedBy[unflagged(current) ?: return current] ?: return current
    }

    while (true) {
        val steps = nextMinesweeperDeductions(state).map { MinesweeperHintStep(it, reliedOn(it)) }
        if (steps.isEmpty()) return null
        val safeSteps = steps.filter { it.deduction.safe.isNotEmpty() }
        if (safeSteps.isNotEmpty()) return safeSteps.firstOrNull { unflagged(it) == null } ?: firstVisibleStep(safeSteps.first())
        for (step in steps) for (mine in step.deduction.mines) {
            if (state.isUnknown(mine)) producedBy[mine] = step
            state.markMine(mine)
        }
    }
}
