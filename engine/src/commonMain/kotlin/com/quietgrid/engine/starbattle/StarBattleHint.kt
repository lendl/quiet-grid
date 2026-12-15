package com.quietgrid.engine.starbattle

sealed interface StarBattleHint {
    data class WrongMark(val row: Int, val col: Int) : StarBattleHint
    data class Deduction(
        val step: StarBattleStep,
        val openCells: Set<Pair<Int, Int>>,
        val chainOpenCells: Set<Pair<Int, Int>> = emptySet(),
    ) : StarBattleHint
    data class Reveal(val row: Int, val col: Int) : StarBattleHint
}

val StarBattleStep.reasonUnits: List<StarBattleUnit>
    get() = when (this) {
        is StarBattleStep.Placement -> units
        is StarBattleStep.Elimination -> contradiction?.units ?: blocks?.units ?: sources
    }

fun starBattleSolutionCells(puzzle: StarBattlePuzzleEntry): List<Pair<Int, Int>> =
    puzzle.solution.flatMapIndexed { row, cols -> cols.sorted().map { col -> row to col } }

fun findStarBattleHint(
    puzzle: StarBattlePuzzleEntry,
    placed: Set<Pair<Int, Int>>,
    excluded: Set<Pair<Int, Int>>,
): StarBattleHint? {
    val solution = starBattleSolutionCells(puzzle)
    val solutionSet = solution.toHashSet()
    solution.firstOrNull { it in excluded && it !in placed }?.let { return StarBattleHint.WrongMark(it.first, it.second) }

    val correct = placed.filter { it in solutionSet }
    if (correct.size == solution.size) return null

    val state = StarBattleSolverState(puzzle.size, puzzle.k, puzzle.regions)
    correct.forEach { (row, col) -> state.place(row, col) }
    excluded.forEach { (row, col) -> state.eliminated[row][col] = true }

    val step = nextStarBattleStep(state)?.let { withoutIdleLinks(state, it) }
    if (step != null) {
        val chain = (step as? StarBattleStep.Elimination)?.takeIf { it.technique == StarBattleTechnique.CHAIN }
        val chainUnits = chain?.let { it.forced.map { link -> link.unit } + it.reasonUnits }.orEmpty()
        return StarBattleHint.Deduction(
            step,
            openCells = step.reasonUnits.flatMap { state.candidatesIn(it) }.toSet(),
            chainOpenCells = chainUnits.flatMap { state.candidatesIn(it) }.toSet(),
        )
    }

    val next = solution.first { it !in placed }
    return StarBattleHint.Reveal(next.first, next.second)
}

private fun withoutIdleLinks(state: StarBattleSolverState, step: StarBattleStep): StarBattleStep {
    val chain = (step as? StarBattleStep.Elimination)?.takeIf { it.technique == StarBattleTechnique.CHAIN && it.forced.isNotEmpty() }
        ?: return step
    val tried = chain.cells.single()
    var kept = chain.forced.map { it.cell to it.unit }
    var shrunk = true
    while (shrunk) {
        shrunk = false
        for (index in kept.indices.reversed()) {
            val without = kept.filterIndexed { i, _ -> i != index }
            if (replayChain(state, tried, without) != null) {
                kept = without
                shrunk = true
                break
            }
        }
    }
    return replayChain(state, tried, kept) ?: chain
}

private fun replayChain(
    state: StarBattleSolverState,
    tried: Pair<Int, Int>,
    moves: List<Pair<Pair<Int, Int>, StarBattleUnit>>,
): StarBattleStep.Elimination? {
    val hypothesis = state.copy()
    hypothesis.place(tried.first, tried.second)
    val links = mutableListOf<StarBattleChainLink>()
    for ((cell, unit) in moves) {
        if (findContradiction(hypothesis) != null) break
        val open = hypothesis.candidatesIn(unit)
        if (cell !in open || open.size != hypothesis.remainingIn(unit)) return null
        links += StarBattleChainLink(cell, unit, open)
        hypothesis.place(cell.first, cell.second)
    }
    val contradiction = findContradiction(hypothesis) ?: return null
    return chainElimination(tried, links, contradiction)
}
