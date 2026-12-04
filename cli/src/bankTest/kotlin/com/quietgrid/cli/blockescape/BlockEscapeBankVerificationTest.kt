package com.quietgrid.cli.blockescape

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.blockescape.BlockEscapePuzzleEntry
import com.quietgrid.engine.blockescape.blockEscapeLayoutKey
import com.quietgrid.engine.blockescape.blockEscapeMinMoves
import com.quietgrid.engine.blockescape.blockEscapeRepeatMoves
import com.quietgrid.engine.blockescape.gradeBlockEscape
import com.quietgrid.engine.blockescape.isValidBlockEscapeLayout
import com.quietgrid.engine.core.Difficulty
import java.io.File
import kotlin.test.assertTrue
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class BlockEscapeBankVerificationTest {
    private val bank: List<BlockEscapePuzzleEntry> = Json { ignoreUnknownKeys = true }
        .decodeFromString(ListSerializer(BlockEscapePuzzleEntry.serializer()), File("$ASSETS_DIR/blockescape_puzzles.json").readText())

    @Test
    fun `every tier has at least 100 puzzles`() {
        Difficulty.entries.forEach { difficulty ->
            assertTrue(bank.count { it.difficulty == difficulty.key } >= 100, difficulty.key)
        }
    }

    @Test
    fun `ids and layouts are unique`() {
        assertEquals(bank.size, bank.map { it.id }.toSet().size)
        assertEquals(bank.size, bank.map { blockEscapeLayoutKey(it.blocks) }.toSet().size)
    }

    @Test
    fun `every puzzle is valid, needs its stored move count and sits in its tier`() {
        bank.forEach { entry ->
            assertTrue(isValidBlockEscapeLayout(entry.blocks), entry.id)
            assertEquals(entry.id, entry.minMoves, blockEscapeMinMoves(entry.blocks))
            assertEquals(entry.id, entry.difficulty, gradeBlockEscape(entry.minMoves) { blockEscapeRepeatMoves(entry.blocks) }?.key)
            assertEquals(entry.id, blockEscapePuzzleId(entry.blocks), entry.id)
        }
    }
}
