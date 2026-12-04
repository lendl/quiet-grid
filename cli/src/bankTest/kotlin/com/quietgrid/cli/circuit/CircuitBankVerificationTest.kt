package com.quietgrid.cli.circuit

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.circuit.CIRCUIT_TIERS
import com.quietgrid.engine.circuit.CircuitPuzzleEntry
import com.quietgrid.engine.circuit.circuitOrientations
import com.quietgrid.engine.circuit.classifyCircuitDifficulty
import com.quietgrid.engine.circuit.countCircuitSolutions
import com.quietgrid.engine.circuit.isCircuitSolved
import com.quietgrid.engine.circuit.solveCircuit
import com.quietgrid.engine.circuit.toBoard
import com.quietgrid.engine.core.Difficulty
import java.io.File
import kotlin.test.assertTrue
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class CircuitBankVerificationTest {
    private val bank: List<CircuitPuzzleEntry> = Json { ignoreUnknownKeys = true }
        .decodeFromString(ListSerializer(CircuitPuzzleEntry.serializer()), File("$ASSETS_DIR/circuit_puzzles.json").readText())

    @Test
    fun `every tier has at least 120 puzzles of its sizes`() {
        Difficulty.entries.forEach { difficulty ->
            val tier = CIRCUIT_TIERS.getValue(difficulty)
            val puzzles = bank.filter { it.difficulty == difficulty.key }
            assertTrue(puzzles.size >= 120, difficulty.key)
            assertTrue(puzzles.all { tier.fits(it.toBoard()) }, difficulty.key)
        }
    }

    @Test
    fun `every size of every tier has at least 30 puzzles`() {
        CIRCUIT_TIERS.forEach { (difficulty, tier) ->
            tier.sizes.forEach { size ->
                assertTrue(bank.count { it.difficulty == difficulty.key && it.rows == size } >= 30, "${difficulty.key} $size")
            }
        }
    }

    @Test
    fun `ids and layouts are unique`() {
        assertEquals(bank.size, bank.map { it.id }.toSet().size)
        assertEquals(bank.size, bank.map { it.solution }.toSet().size)
    }

    @Test
    fun `every start is the solution with each tile turned out of place`() {
        bank.forEach { entry ->
            assertEquals(entry.id, entry.rows * entry.cols, entry.start.size)
            entry.start.indices.forEach { cell ->
                assertTrue(entry.start[cell] in circuitOrientations(entry.solution[cell]), entry.id)
                assertTrue(entry.start[cell] != entry.solution[cell], entry.id)
            }
        }
    }

    @Test
    fun `every puzzle has one answer, matches its stored solution and its tier`() {
        bank.forEach { entry ->
            val board = entry.toBoard()
            val shapes = entry.solution.toIntArray()
            assertTrue(isCircuitSolved(board, shapes), entry.id)
            assertEquals(entry.id, 1, countCircuitSolutions(board, shapes))
            assertEquals(entry.id, entry.difficulty, classifyCircuitDifficulty(board, solveCircuit(board, shapes))?.key)
        }
    }
}
