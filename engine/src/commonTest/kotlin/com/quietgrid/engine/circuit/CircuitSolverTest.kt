package com.quietgrid.engine.circuit

import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test

class CircuitSolverTest {
    private val u = CIRCUIT_UP
    private val r = CIRCUIT_RIGHT
    private val d = CIRCUIT_DOWN
    private val l = CIRCUIT_LEFT

    private val comb = intArrayOf(
        r or d, l or r or d, l or d,
        u or d, u or d, u or d,
        u, u, u,
    )

    @Test
    fun `edge matching alone solves a small flat board`() {
        val board = CircuitBoard(3, 3, 4)
        val result = solveCircuit(board, comb)
        assertTrue(result.solved)
        assertContentEquals(comb, result.masks)
        assertEquals(1, countCircuitSolutions(board, comb))
        assertTrue(result.steps.all { it.technique == CircuitTechnique.EDGE_MATCH })
    }

    @Test
    fun `the logic solver finishes only puzzles with one answer`() {
        val board = CircuitBoard(2, 2, 0)
        val shapes = intArrayOf(r or d, l, u, u)
        val unique = countCircuitSolutions(board, shapes)
        val result = solveCircuit(board, shapes)
        assertEquals(unique == 1, result.solved)
    }

    @Test
    fun `a closed loop of forced links is a contradiction`() {
        val board = CircuitBoard(2, 2, 0)
        val state = CircuitSolverState.withFixed(board, intArrayOf(r or d, r or d, r or d, r or d), mapOf(0 to (r or d), 1 to (l or d), 2 to (u or r), 3 to (u or l)))
        assertTrue(hasCircuitContradiction(state))
    }

    @Test
    fun `no loop removes the orientation that would close a ring`() {
        val board = CircuitBoard(2, 3, 0)
        val shapes = intArrayOf(r or d, l or r or d, l, u or r, l or u, u)
        val fixed = mapOf(0 to (r or d))
        val state = CircuitSolverState.withFixed(board, shapes, fixed)
        val deduction = findCircuitNoLoop(state)!!
        assertEquals(4, deduction.cell)
        assertFalse(deduction.keep and (1 shl (l or u)) != 0)
    }

    @Test
    fun `wrapped boards solve through what-if steps`() {
        val board = CircuitBoard(3, 3, 4, wrap = true)
        val solution = intArrayOf(r, l or r or d, l, u or d, u or d, d, u or r, u or l, u)
        val result = solveCircuit(board, solution)
        if (countCircuitSolutions(board, solution) == 1) assertTrue(result.solved) else assertFalse(result.solved)
    }

    @Test
    fun `hints point at a logically forced tile then at locked mistakes then stop`() {
        val puzzle = CircuitPuzzleEntry("comb", 3, 3, "easy", 4, solution = comb.toList(), start = comb.map { rotateCircuitMask(it) })
        val start = puzzle.start.toIntArray()
        val hint = findCircuitHint(puzzle, start, BooleanArray(9))!!
        assertFalse(hint.isMistake)
        assertEquals(comb[hint.cell], hint.mask)
        assertEquals(CircuitTechnique.EDGE_MATCH, hint.technique)

        val locked = BooleanArray(9).also { it[0] = true }
        val mistake = findCircuitHint(puzzle, start, locked)!!
        assertTrue(mistake.isMistake)
        assertEquals(0, mistake.cell)

        assertNull(findCircuitHint(puzzle, comb.copyOf(), BooleanArray(9)))
    }

    private fun hintWalk(puzzle: CircuitPuzzleEntry): List<CircuitHint> {
        val current = puzzle.start.toIntArray()
        val locked = BooleanArray(current.size)
        val hints = mutableListOf<CircuitHint>()
        while (hints.size < current.size) {
            val hint = findCircuitHint(puzzle, current, locked) ?: break
            hints += hint
            current[hint.cell] = hint.mask
            locked[hint.cell] = true
        }
        return hints
    }

    private val plainPuzzle = CircuitPuzzleEntry(
        "plain", 5, 5, "easy", 12,
        solution = LOGIC_COMPLETE_TREE.toList(),
        start = LOGIC_COMPLETE_TREE.map { rotateCircuitMask(it) },
    )

    private val wrappedPuzzle = CircuitPuzzleEntry(
        "wrapped", 5, 5, "hard", 12, wrap = true,
        solution = LOGIC_COMPLETE_WRAPPED_TREE.toList(),
        start = LOGIC_COMPLETE_WRAPPED_TREE.map { rotateCircuitMask(it) },
    )

    @Test
    fun `following every hint on a logic-complete board solves it`() {
        val hints = hintWalk(plainPuzzle)
        assertEquals(plainPuzzle.solution, hints.fold(plainPuzzle.start.toMutableList()) { board, hint -> board.also { it[hint.cell] = hint.mask } })
    }

    @Test
    fun `every hint on a logic-complete board matches the solution`() {
        hintWalk(plainPuzzle).forEach { assertEquals(plainPuzzle.solution[it.cell], it.mask, "cell ${it.cell}") }
    }

    @Test
    fun `following every hint on a wrapped board solves it`() {
        val hints = hintWalk(wrappedPuzzle)
        assertEquals(wrappedPuzzle.solution, hints.fold(wrappedPuzzle.start.toMutableList()) { board, hint -> board.also { it[hint.cell] = hint.mask } })
    }

    @Test
    fun `every hint on a wrapped board names a technique and matches the solution`() {
        hintWalk(wrappedPuzzle).forEach { hint ->
            assertEquals(wrappedPuzzle.solution[hint.cell] to true, hint.mask to (hint.technique != null), "cell ${hint.cell}")
        }
    }

    @Test
    fun `a locked wrong tile is reported before any deduction`() {
        val puzzle = CircuitPuzzleEntry("comb", 3, 3, "easy", 4, solution = comb.toList(), start = comb.map { rotateCircuitMask(it) })
        val current = comb.copyOf().also { it[6] = rotateCircuitMask(comb[6]) }
        val locked = BooleanArray(9).also {
            it[0] = true
            it[6] = true
        }
        val hint = findCircuitHint(puzzle, current, locked)!!
        assertEquals(6, hint.cell)
        assertTrue(hint.isMistake)
        assertNull(hint.technique)
        assertEquals(comb[6], hint.mask)
    }
}
