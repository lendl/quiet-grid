package com.quietgrid.app.games.starbattle

import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.StarBattleSolverState
import com.quietgrid.engine.starbattle.apply
import com.quietgrid.engine.starbattle.nextStarBattleStep
import com.quietgrid.engine.starbattle.starBattleSolutionCells

val HINT_TEST_REGIONS = listOf(
    listOf(1, 1, 1, 0, 0, 2, 2, 2),
    listOf(1, 1, 1, 0, 2, 2, 2, 4),
    listOf(5, 1, 3, 2, 2, 4, 4, 4),
    listOf(5, 1, 3, 3, 4, 4, 4, 7),
    listOf(5, 4, 4, 4, 4, 6, 4, 7),
    listOf(5, 4, 5, 5, 4, 6, 7, 7),
    listOf(5, 5, 5, 5, 5, 6, 7, 7),
    listOf(5, 5, 5, 5, 5, 7, 7, 7),
)

val HINT_TEST_PUZZLE: StarBattlePuzzleEntry = run {
    val state = StarBattleSolverState(HINT_TEST_REGIONS.size, 1, HINT_TEST_REGIONS)
    while (!state.isSolved()) state.apply(checkNotNull(nextStarBattleStep(state)))
    StarBattlePuzzleEntry("hint-test", HINT_TEST_REGIONS.size, "hard", 1, HINT_TEST_REGIONS, state.placedCols.map { it.sorted() })
}

val HINT_TEST_STARS: Set<Pair<Int, Int>> = starBattleSolutionCells(HINT_TEST_PUZZLE).toSet()

fun StarBattleSession.withCell(row: Int, col: Int, state: StarBattleCellState): StarBattleSession =
    copy(cells = cells.mapIndexed { r, line -> line.mapIndexed { c, cell -> if (r == row && c == col) state else cell } })
