package com.quietgrid.cli.starbattle

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.starbattle.StarBattleHint
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.StarBattleSolverState
import com.quietgrid.engine.starbattle.StarBattleStep
import com.quietgrid.engine.starbattle.StarBattleTechnique
import com.quietgrid.engine.starbattle.candidatesIn
import com.quietgrid.engine.starbattle.cells
import com.quietgrid.engine.starbattle.findStarBattleHint
import com.quietgrid.engine.starbattle.reasonUnits
import com.quietgrid.engine.starbattle.remainingIn
import com.quietgrid.engine.starbattle.starBattleSolutionCells
import java.io.File
import kotlin.random.Random
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

private val bankJson = Json { ignoreUnknownKeys = true }

class StarBattleHintBankTest {
    private val bank: List<StarBattlePuzzleEntry> =
        bankJson.decodeFromString(ListSerializer(StarBattlePuzzleEntry.serializer()), File("$ASSETS_DIR/starbattle_puzzles.json").readText())

    @Test
    fun `hints solve every bank puzzle from an empty board without reveals`() {
        bank.forEach { entry ->
            assertEquals(entry.id, 0, followHints(entry, mutableSetOf()))
        }
    }

    @Test
    fun `hints stay correct when the player has extra X marks`() {
        val random = Random(7)
        bank.forEach { entry ->
            val solution = starBattleSolutionCells(entry).toSet()
            val excluded = mutableSetOf<Pair<Int, Int>>()
            for (row in 0 until entry.size) for (col in 0 until entry.size) {
                if ((row to col) !in solution && random.nextInt(4) == 0) excluded.add(row to col)
            }
            followHints(entry, excluded)
        }
    }

    private fun followHints(entry: StarBattlePuzzleEntry, excluded: MutableSet<Pair<Int, Int>>): Int {
        val solution = starBattleSolutionCells(entry).toSet()
        val placed = mutableSetOf<Pair<Int, Int>>()
        var reveals = 0
        repeat(entry.size * entry.size + solution.size + 1) {
            when (val hint = findStarBattleHint(entry, placed, excluded)) {
                null -> {
                    assertEquals(entry.id, solution, placed)
                    return reveals
                }
                is StarBattleHint.WrongMark -> error("${entry.id}: unexpected wrong mark $hint")
                is StarBattleHint.Reveal -> {
                    assertTrue((hint.row to hint.col) in solution, entry.id)
                    reveals++
                    placed.add(hint.row to hint.col)
                }
                is StarBattleHint.Deduction -> {
                    checkDeduction(entry, solution, hint, stateOf(entry, placed, excluded))
                    when (val step = hint.step) {
                        is StarBattleStep.Placement -> placed.addAll(step.cells)
                        is StarBattleStep.Elimination -> excluded.addAll(step.cells)
                    }
                }
            }
        }
        error("${entry.id}: hints did not finish the puzzle")
    }

    private fun stateOf(entry: StarBattlePuzzleEntry, placed: Set<Pair<Int, Int>>, excluded: Set<Pair<Int, Int>>): StarBattleSolverState {
        val state = StarBattleSolverState(entry.size, entry.k, entry.regions)
        placed.forEach { (row, col) -> state.place(row, col) }
        excluded.forEach { (row, col) -> state.eliminated[row][col] = true }
        return state
    }

    private fun checkDeduction(
        entry: StarBattlePuzzleEntry,
        solution: Set<Pair<Int, Int>>,
        hint: StarBattleHint.Deduction,
        state: StarBattleSolverState,
    ) {
        val regions = entry.regions
        val step = hint.step
        val reasonCells = step.reasonUnits.flatMap { it.cells(regions) }.toSet()
        assertTrue(step.reasonUnits.isNotEmpty(), entry.id)
        assertEquals(entry.id, step.reasonUnits.flatMap { state.candidatesIn(it) }.toSet(), hint.openCells)
        assertTrue(reasonCells.containsAll(hint.openCells), entry.id)
        when (step) {
            is StarBattleStep.Placement -> {
                assertTrue(step.cells.isNotEmpty(), entry.id)
                assertTrue(solution.containsAll(step.cells), entry.id)
                if (step.technique == StarBattleTechnique.BLOCKS) {
                    val blocks = assertNotNull(step.blocks, entry.id)
                    assertEquals(entry.id, step.cells, blocks.squares.mapNotNull { it.star })
                } else {
                    assertEquals(entry.id, step.cells.toSet(), hint.openCells)
                }
            }
            is StarBattleStep.Elimination -> {
                assertTrue(step.cells.isNotEmpty(), entry.id)
                assertTrue(step.cells.none { it in solution }, entry.id)
                when (step.technique) {
                    StarBattleTechnique.CHAIN -> checkChain(entry, hint, step, state)
                    StarBattleTechnique.COVER, StarBattleTechnique.TOUCH -> {
                        val contradiction = assertNotNull(step.contradiction, entry.id)
                        val hypothesis = state.copy()
                        val (row, col) = step.cells.single()
                        hypothesis.place(row, col)
                        assertEquals(entry.id, contradiction.units.flatMap { hypothesis.candidatesIn(it) }, contradiction.openCells)
                    }
                    StarBattleTechnique.BLOCKS -> {
                        val blocks = assertNotNull(step.blocks, entry.id)
                        assertEquals(entry.id, step.cells.toSet(), (blocks.shared + blocks.squares.flatMap { it.ruledOut }).toSet())
                    }
                    else -> {
                        assertTrue(step.targets.isNotEmpty(), entry.id)
                        assertTrue(step.targets.flatMap { it.cells(regions) }.containsAll(step.cells), entry.id)
                    }
                }
            }
        }
    }

    private fun checkChain(entry: StarBattlePuzzleEntry, hint: StarBattleHint.Deduction, step: StarBattleStep.Elimination, state: StarBattleSolverState) {
        val contradiction = assertNotNull(step.contradiction, entry.id)
        assertEquals(entry.id, step.forced.size, step.chainDepth)
        val chainUnits = step.forced.map { it.unit } + contradiction.units
        assertEquals(entry.id, chainUnits.flatMap { state.candidatesIn(it) }.toSet(), hint.chainOpenCells)
        val hypothesis = state.copy()
        val (row, col) = step.cells.single()
        hypothesis.place(row, col)
        step.forced.forEach { link ->
            assertEquals(entry.id, link.unitOpenCells, hypothesis.candidatesIn(link.unit))
            assertEquals(entry.id, hypothesis.remainingIn(link.unit), link.unitOpenCells.size)
            hypothesis.place(link.cell.first, link.cell.second)
        }
        assertEquals(entry.id, contradiction.units.flatMap { hypothesis.candidatesIn(it) }, contradiction.openCells)
    }
}
