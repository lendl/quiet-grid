package com.quietgrid.engine.minesweeper

enum class MinesweeperHintPattern {
    ONLY_ONE_POSSIBLE_MINE,
    GUARANTEED_SAFE_TILE,
    FULL_CLUE_RESOLUTION,
    CLUE_PAIR,
    MINES_LEFT,
}

data class MinesweeperPatternStep(
    val pattern: MinesweeperHintPattern,
    val evidence: List<Int>,
    val targets: List<Int>,
    val primaryClue: Int?,
    val secondaryClue: Int?,
)

fun findMinesweeperPatternStep(rows: Int, cols: Int, view: IntArray): MinesweeperPatternStep? {
    val board = PatternBoard(rows, cols, view)
    val clues = board.clues()
    if (clues.isEmpty()) return null
    val forcedMines = board.forcedMines(clues)
    return board.onlyOnePossibleMine(clues, forcedMines)?.withPattern(MinesweeperHintPattern.ONLY_ONE_POSSIBLE_MINE)
        ?: board.guaranteedSafeTile(clues, forcedMines)?.withPattern(MinesweeperHintPattern.GUARANTEED_SAFE_TILE)
}

private data class PatternCandidate(
    val evidence: List<Int>,
    val targets: List<Int>,
    val primaryClue: Int?,
    val secondaryClue: Int? = null,
) {
    fun withPattern(pattern: MinesweeperHintPattern) =
        MinesweeperPatternStep(pattern, evidence, targets, primaryClue, secondaryClue)
}

private class ClueState(val unresolved: List<Int>, val forcedMines: List<Int>, val remainingMines: Int)

private fun sortedDistinct(cells: List<Int>): List<Int> = cells.distinct().sorted()

private fun fewestTargetsThenClue(candidates: List<PatternCandidate>): PatternCandidate? =
    candidates.minWithOrNull(
        compareBy<PatternCandidate> { it.targets.size }.thenComparator { a, b ->
            val ca = a.primaryClue
            val cb = b.primaryClue
            if (ca == null || cb == null) 0 else ca.compareTo(cb)
        },
    )

private class PatternBoard(val rows: Int, val cols: Int, val view: IntArray) {
    fun neighbors(cell: Int): IntArray = minesweeperNeighbors(rows, cols, cell, MinesweeperGridShape.SQUARE)

    fun isUnknown(cell: Int) = view[cell] == MINESWEEPER_HIDDEN

    fun isClue(cell: Int) = view[cell] > 0

    fun clues(): List<Int> = view.indices.filter(::isClue)

    fun clueState(clue: Int, forcedMines: Set<Int>): ClueState {
        val unknown = neighbors(clue).filter(::isUnknown)
        val forced = unknown.filter { it in forcedMines }
        return ClueState(unknown.filter { it !in forcedMines }, forced, view[clue] - forced.size)
    }

    fun forcedMines(clues: List<Int>): Set<Int> {
        val forced = mutableSetOf<Int>()
        var changed = true
        while (changed) {
            changed = false
            for (clue in clues) {
                val state = clueState(clue, forced)
                if (state.remainingMines <= 0 || state.remainingMines != state.unresolved.size) continue
                for (cell in state.unresolved) if (forced.add(cell)) changed = true
            }
            for (i in clues.indices) for (j in (i + 1) until clues.size) {
                val stateA = clueState(clues[i], forced)
                val stateB = clueState(clues[j], forced)
                for ((subset, superset) in listOf(stateA to stateB, stateB to stateA)) {
                    if (subset.remainingMines < 0 || superset.remainingMines < 0 ||
                        subset.unresolved.isEmpty() || superset.unresolved.isEmpty() ||
                        !superset.unresolved.containsAll(subset.unresolved)
                    ) continue
                    val extra = superset.unresolved - subset.unresolved.toSet()
                    val diff = superset.remainingMines - subset.remainingMines
                    if (diff <= 0 || diff != extra.size) continue
                    for (cell in extra) if (forced.add(cell)) changed = true
                }
            }
        }
        return forced
    }

    private fun overfilledByMineAt(clue: Int, candidate: Int, forcedMines: Set<Int>): Boolean {
        if (!isClue(clue)) return false
        val state = clueState(clue, forcedMines)
        if (candidate !in state.unresolved) return false
        val assumedMines = state.forcedMines.size + 1
        return assumedMines > view[clue] || view[clue] - assumedMines > state.unresolved.size - 1
    }

    fun contradictingClues(candidate: Int, forcedMines: Set<Int>): List<Int> =
        neighbors(candidate).filter { overfilledByMineAt(it, candidate, forcedMines) }.sorted()

    fun onlyOnePossibleMine(clues: List<Int>, forcedMines: Set<Int>): PatternCandidate? {
        val candidates = mutableListOf<PatternCandidate>()
        for (i in clues.indices) for (j in (i + 1) until clues.size) {
            val a = clues[i]
            val b = clues[j]
            val stateA = clueState(a, forcedMines)
            val stateB = clueState(b, forcedMines)
            for ((subsetClue, supersetClue, subset, superset) in listOf(Quad(a, b, stateA, stateB), Quad(b, a, stateB, stateA))) {
                if (subset.remainingMines != 1 || superset.remainingMines != 1 ||
                    subset.unresolved.isEmpty() || superset.unresolved.isEmpty() ||
                    !superset.unresolved.containsAll(subset.unresolved)
                ) continue
                val extra = (superset.unresolved - subset.unresolved.toSet()).sorted()
                if (extra.isEmpty()) continue
                candidates.add(
                    PatternCandidate(
                        evidence = sortedDistinct(listOf(subsetClue, supersetClue) + subset.unresolved + superset.unresolved),
                        targets = extra,
                        primaryClue = supersetClue,
                        secondaryClue = subsetClue,
                    ),
                )
            }
        }
        return fewestTargetsThenClue(candidates)
    }

    fun guaranteedSafeTile(clues: List<Int>, forcedMines: Set<Int>): PatternCandidate? {
        val cells = sortedDistinct(clues.flatMap { clueState(it, forcedMines).unresolved })
        return fewestTargetsThenClue(
            cells.mapNotNull { candidate ->
                val contradictions = contradictingClues(candidate, forcedMines)
                val primary = contradictions.firstOrNull() ?: return@mapNotNull null
                PatternCandidate(
                    evidence = sortedDistinct(listOf(candidate) + contradictions),
                    targets = listOf(candidate),
                    primaryClue = primary,
                    secondaryClue = contradictions.getOrNull(1),
                )
            },
        )
    }
}

private data class Quad(val subsetClue: Int, val supersetClue: Int, val subset: ClueState, val superset: ClueState)
