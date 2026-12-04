package com.quietgrid.cli.hashi

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.hashi.HashiPuzzleEntry
import com.quietgrid.engine.hashi.classifyHashiDifficulty
import com.quietgrid.engine.hashi.countHashiSolutions
import com.quietgrid.engine.hashi.isHashiSolved
import com.quietgrid.engine.hashi.solveHashi
import com.quietgrid.engine.hashi.toBoard
import java.io.File
import kotlin.test.assertTrue
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class HashiBankVerificationTest {
    private val bank: List<HashiPuzzleEntry> = Json { ignoreUnknownKeys = true }
        .decodeFromString(ListSerializer(HashiPuzzleEntry.serializer()), File("$ASSETS_DIR/hashi_puzzles.json").readText())

    @Test
    fun `every tier has at least 100 puzzles`() {
        Difficulty.entries.forEach { difficulty ->
            assertTrue(bank.count { it.difficulty == difficulty.key } >= 100, difficulty.key)
        }
    }

    @Test
    fun `ids and layouts are unique`() {
        assertEquals(bank.size, bank.map { it.id }.toSet().size)
        assertEquals(bank.size, bank.map { it.islands }.toSet().size)
    }

    @Test
    fun `every puzzle has one answer, matches its stored solution and its tier`() {
        bank.forEach { entry ->
            val board = entry.toBoard()
            assertTrue(isHashiSolved(board, board.countsFromBridges(entry.solution)), entry.id)
            assertEquals(entry.id, 1, countHashiSolutions(board))
            assertEquals(entry.id, entry.difficulty, classifyHashiDifficulty(solveHashi(board))?.key)
        }
    }
}
