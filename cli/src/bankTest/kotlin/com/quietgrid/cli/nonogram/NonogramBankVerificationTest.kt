package com.quietgrid.cli.nonogram

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import com.quietgrid.engine.nonogram.buildNonogramClues
import com.quietgrid.engine.nonogram.countNonogramSolutions
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Test

class NonogramBankVerificationTest {
    private val bank: List<NonogramPuzzleEntry> = Json { ignoreUnknownKeys = true }
        .decodeFromString(ListSerializer(NonogramPuzzleEntry.serializer()), File("$ASSETS_DIR/nonogram_puzzles.json").readText())

    @Test
    fun `every tier has at least 140 puzzles in sizes the tier allows`() {
        Difficulty.entries.forEach { difficulty ->
            val tier = bank.filter { it.difficulty == difficulty.key }
            assertTrue(tier.size >= 140, difficulty.key)
            tier.forEach { entry -> assertTrue((entry.rows to entry.cols) in nonogramSizesForDifficulty(difficulty), entry.id) }
        }
    }

    @Test
    fun `ids and pictures are unique`() {
        assertEquals(bank.size, bank.map { it.id }.toSet().size)
        assertEquals(bank.size, bank.map { it.solution }.toSet().size)
    }

    @Test
    fun `no puzzle has an empty row or column`() {
        bank.forEach { entry -> assertFalse(hasEmptyLine(entry.solution), entry.id) }
    }

    @Test
    fun `every puzzle has exactly one answer`() {
        bank.forEach { entry ->
            val rowClues = entry.solution.map(::buildNonogramClues)
            val colClues = (0 until entry.cols).map { c -> buildNonogramClues(entry.solution.map { it[c] }) }
            assertEquals(1, countNonogramSolutions(rowClues, colClues), entry.id)
        }
    }

    @Test
    fun `every puzzle grades at its stored tier and needs real logic`() {
        bank.forEach { entry -> assertEquals(NonogramVerdict.Ok, nonogramVerdict(entry), entry.id) }
    }
}
