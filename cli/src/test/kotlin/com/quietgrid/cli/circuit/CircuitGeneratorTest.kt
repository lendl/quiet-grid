package com.quietgrid.cli.circuit

import com.quietgrid.engine.circuit.CIRCUIT_TIERS
import com.quietgrid.engine.circuit.CircuitBoard
import com.quietgrid.engine.circuit.circuitArmCount
import com.quietgrid.engine.circuit.circuitTeeCount
import com.quietgrid.engine.circuit.classifyCircuitDifficulty
import com.quietgrid.engine.circuit.countCircuitSolutions
import com.quietgrid.engine.circuit.isCircuitSolved
import com.quietgrid.engine.circuit.solveCircuit
import com.quietgrid.engine.circuit.toBoard
import com.quietgrid.engine.core.Difficulty
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

class CircuitGeneratorTest {
    private fun board(size: Int, wrap: Boolean = false) = CircuitBoard(size, size, circuitSourceCell(size, size), wrap)

    @Test
    fun `a random tree spans the board without crosses`() {
        listOf(false, true).forEach { wrap ->
            val board = board(6, wrap)
            val tree = assertNotNull(randomCircuitTree(board, Random(0)), "wrap=$wrap")
            assertTrue(isCircuitSolved(board, tree), "wrap=$wrap")
            assertTrue(tree.all { circuitArmCount(it) in 1..CIRCUIT_MAX_ARMS }, "wrap=$wrap")
        }
    }

    @Test
    fun `a mutated tree still spans the board`() {
        listOf(false, true).forEach { wrap ->
            val board = board(6, wrap)
            val random = Random(0)
            val tree = assertNotNull(randomCircuitTree(board, random), "wrap=$wrap")
            assertTrue(isCircuitSolved(board, assertNotNull(mutateCircuitTree(board, tree, random), "wrap=$wrap")), "wrap=$wrap")
        }
    }

    @Test
    fun `a capped tree never exceeds the T-tile cap`() {
        val tree = assertNotNull(randomCircuitTree(board(5), Random(5), maxTees = 2))
        assertTrue(isCircuitSolved(board(5), tree))
        assertTrue(circuitTeeCount(tree) <= 2)
    }

    @Test
    fun `a capped mutation never exceeds the T-tile cap`() {
        val random = Random(5)
        val tree = assertNotNull(randomCircuitTree(board(5), random, maxTees = 2))
        val mutated = assertNotNull(mutateCircuitTree(board(5), tree, random, maxTees = 2))
        assertTrue(isCircuitSolved(board(5), mutated))
        assertTrue(circuitTeeCount(mutated) <= 2)
    }

    @Test
    fun `the logic solver finishes a tree with one answer`() {
        mapOf(false to 0, true to 0).forEach { (wrap, seed) ->
            val board = board(5, wrap)
            val tree = assertNotNull(randomCircuitTree(board, Random(seed)), "wrap=$wrap")
            assertEquals(1, countCircuitSolutions(board, tree), "wrap=$wrap")
            assertTrue(solveCircuit(board, tree).solved, "wrap=$wrap")
        }
    }

    @Test
    fun `the logic solver stalls on a tree with several answers`() {
        mapOf(false to 11, true to 4).forEach { (wrap, seed) ->
            val board = board(5, wrap)
            val tree = assertNotNull(randomCircuitTree(board, Random(seed)), "wrap=$wrap")
            assertTrue(countCircuitSolutions(board, tree) > 1, "wrap=$wrap")
            assertFalse(solveCircuit(board, tree).solved, "wrap=$wrap")
        }
    }

    @Test
    fun `seeded puzzles have one answer on every tier`() {
        seeded.forEach { (difficulty, entry) -> assertEquals(1, countCircuitSolutions(entry.toBoard(), entry.solution.toIntArray()), "$difficulty") }
    }

    @Test
    fun `seeded puzzles are solvable by logic on every tier`() {
        seeded.forEach { (difficulty, entry) -> assertTrue(solveCircuit(entry.toBoard(), entry.solution.toIntArray()).solved, "$difficulty") }
    }

    @Test
    fun `seeded puzzles grade into the requested tier`() {
        seeded.forEach { (difficulty, entry) ->
            assertEquals(difficulty, classifyCircuitDifficulty(entry.toBoard(), solveCircuit(entry.toBoard(), entry.solution.toIntArray())))
        }
    }

    @Test
    fun `seeded puzzles use the wrap setting of their tier`() {
        seeded.forEach { (difficulty, entry) -> assertEquals(CIRCUIT_TIERS.getValue(difficulty).wrap, entry.wrap, "$difficulty") }
    }

    @Test
    fun `a six by six easy puzzle has one answer and grades as easy`() {
        val entry = assertNotNull(generateCircuitPuzzle(Difficulty.EASY, Random(1), size = 6))
        val board = entry.toBoard()
        val shapes = entry.solution.toIntArray()
        assertEquals(6 to 6, entry.rows to entry.cols)
        assertEquals(1, countCircuitSolutions(board, shapes))
        assertEquals(Difficulty.EASY, classifyCircuitDifficulty(board, solveCircuit(board, shapes)))
    }

    @Test
    fun `without a size the board size comes from the tier`() {
        val entry = assertNotNull(generateCircuitPuzzle(Difficulty.EASY, Random(2)))
        assertEquals(entry.rows, entry.cols)
        assertTrue(entry.rows in CIRCUIT_TIERS.getValue(Difficulty.EASY).sizes)
    }

    @Test
    fun `a size outside the tier is refused`() {
        assertFailsWith<IllegalArgumentException> { generateCircuitPuzzle(Difficulty.EASY, Random(1), size = 7) }
    }
}

private val seeded by lazy {
    mapOf(Difficulty.EASY to (1 to 5), Difficulty.MEDIUM to (7 to 7), Difficulty.HARD to (3 to 7), Difficulty.EXPERT to (9 to 8))
        .mapValues { (difficulty, seedAndSize) ->
            val (seed, size) = seedAndSize
            assertNotNull(generateCircuitPuzzle(difficulty, Random(seed), size = size), "$difficulty")
        }
}
