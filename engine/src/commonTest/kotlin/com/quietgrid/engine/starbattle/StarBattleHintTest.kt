package com.quietgrid.engine.starbattle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun solvedPuzzle(regions: List<List<Int>>, k: Int): StarBattlePuzzleEntry {
    val state = StarBattleSolverState(regions.size, k, regions)
    while (!state.isSolved()) state.apply(checkNotNull(nextStarBattleStep(state)))
    return StarBattlePuzzleEntry("hint-test", regions.size, "hard", k, regions, state.placedCols.map { it.sorted() })
}

private val HINT_PUZZLE = solvedPuzzle(CHAIN_REGIONS, 1)

private fun chainHolds(base: StarBattleSolverState, tried: Pair<Int, Int>, links: List<StarBattleChainLink>): Boolean {
    val hypothesis = base.copy()
    hypothesis.place(tried.first, tried.second)
    for (link in links) {
        val open = hypothesis.candidatesIn(link.unit)
        if (link.cell !in open || open.size != hypothesis.remainingIn(link.unit)) return false
        hypothesis.place(link.cell.first, link.cell.second)
    }
    return findContradiction(hypothesis) != null
}

class StarBattleHintTest {
    @Test
    fun `following hints from an empty board places every star without reveals`() {
        val placed = mutableSetOf<Pair<Int, Int>>()
        val excluded = mutableSetOf<Pair<Int, Int>>()
        val solution = starBattleSolutionCells(HINT_PUZZLE).toSet()
        repeat(200) {
            when (val hint = findStarBattleHint(HINT_PUZZLE, placed, excluded)) {
                null -> {
                    assertEquals(solution, placed)
                    return
                }
                is StarBattleHint.Deduction -> when (val step = hint.step) {
                    is StarBattleStep.Placement -> {
                        assertTrue(solution.containsAll(step.cells))
                        placed.addAll(step.cells)
                    }
                    is StarBattleStep.Elimination -> {
                        assertTrue(step.cells.isNotEmpty())
                        assertTrue(step.cells.none { it in solution })
                        excluded.addAll(step.cells)
                    }
                }
                else -> error("unexpected hint $hint")
            }
        }
        error("hints did not finish the puzzle")
    }

    @Test
    fun `an X on a star's cell is reported before any deduction`() {
        val star = starBattleSolutionCells(HINT_PUZZLE)[3]
        val hint = findStarBattleHint(HINT_PUZZLE, placed = emptySet(), excluded = setOf(star))
        assertEquals(StarBattleHint.WrongMark(star.first, star.second), hint)
    }

    @Test
    fun `a finished board has no hint`() {
        assertNull(findStarBattleHint(HINT_PUZZLE, starBattleSolutionCells(HINT_PUZZLE).toSet(), emptySet()))
    }

    @Test
    fun `chain hints keep only the forced stars the contradiction needs`() {
        val placed = mutableSetOf<Pair<Int, Int>>()
        val excluded = mutableSetOf<Pair<Int, Int>>()
        while (true) {
            val hint = assertIs<StarBattleHint.Deduction>(findStarBattleHint(HINT_PUZZLE, placed, excluded))
            val step = hint.step
            if (step is StarBattleStep.Elimination && step.technique == StarBattleTechnique.CHAIN) {
                val base = StarBattleSolverState(HINT_PUZZLE.size, HINT_PUZZLE.k, HINT_PUZZLE.regions)
                placed.forEach { (row, col) -> base.place(row, col) }
                excluded.forEach { (row, col) -> base.eliminated[row][col] = true }
                val tried = step.cells.single()
                assertEquals(step.forced.size, step.chainDepth)
                assertTrue(chainHolds(base, tried, step.forced))
                step.forced.indices.forEach { index ->
                    assertFalse(chainHolds(base, tried, step.forced.filterIndexed { i, _ -> i != index }))
                }
                val chainUnits = step.forced.map { it.unit } + assertNotNull(step.contradiction).units
                assertEquals(chainUnits.flatMap { base.candidatesIn(it) }.toSet(), hint.chainOpenCells)
                return
            }
            when (step) {
                is StarBattleStep.Placement -> placed.addAll(step.cells)
                is StarBattleStep.Elimination -> excluded.addAll(step.cells)
            }
        }
    }

    @Test
    fun `open cells are the open cells of the units the step reasons from`() {
        val hint = assertIs<StarBattleHint.Deduction>(findStarBattleHint(HINT_PUZZLE, emptySet(), emptySet()))
        val state = StarBattleSolverState(HINT_PUZZLE.size, HINT_PUZZLE.k, HINT_PUZZLE.regions)
        assertEquals(hint.step.reasonUnits.flatMap { state.candidatesIn(it) }.toSet(), hint.openCells)
        assertTrue(hint.chainOpenCells.isEmpty())
    }

    @Test
    fun `units list their cells`() {
        assertEquals((0 until 8).map { 2 to it }, StarBattleUnit(StarBattleUnitKind.ROW, 2).cells(CHAIN_REGIONS))
        assertEquals((0 until 8).map { it to 4 }, StarBattleUnit(StarBattleUnitKind.COLUMN, 4).cells(CHAIN_REGIONS))
        assertEquals(listOf(0 to 3, 0 to 4, 1 to 3), StarBattleUnit(StarBattleUnitKind.REGION, 0).cells(CHAIN_REGIONS))
    }
}
