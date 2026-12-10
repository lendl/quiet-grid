package com.quietgrid.cli.journey

import com.quietgrid.cli.ASSETS_DIR
import com.quietgrid.engine.animaldoku.AnimalDokuPuzzleEntry
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import com.quietgrid.engine.killersudoku.KillerSudokuPuzzleEntry
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.sudoku.SudokuPuzzleEntry
import java.io.File
import kotlin.test.assertTrue
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Test

class JourneyBankFieldsTest {
    private val assets = ASSETS_DIR

    private fun assertKnownFields(file: String, serializer: KSerializer<*>) {
        val known = (0 until serializer.descriptor.elementsCount).map { serializer.descriptor.getElementName(it) }.toSet()
        assertTrue("rating" in known, serializer.descriptor.serialName)
        Json.parseToJsonElement(File("$assets/$file").readText()).jsonArray.forEach { element ->
            val unknown = element.jsonObject.keys - known
            assertTrue(unknown.isEmpty(), "$file has unknown fields $unknown")
        }
    }

    @Test
    fun `every committed journey bank object uses only fields its model knows`() {
        assertKnownFields("animaldoku_puzzles.json", AnimalDokuPuzzleEntry.serializer())
        assertKnownFields("starbattle_puzzles.json", StarBattlePuzzleEntry.serializer())
        assertKnownFields("sudoku_puzzles.json", SudokuPuzzleEntry.serializer())
        assertKnownFields("minisudoku_puzzles.json", SudokuPuzzleEntry.serializer())
        assertKnownFields("killersudoku_puzzles.json", KillerSudokuPuzzleEntry.serializer())
        assertKnownFields("takuzu_puzzles.json", com.quietgrid.engine.takuzu.TakuzuPuzzleEntry.serializer())
        assertKnownFields("nonogram_puzzles.json", com.quietgrid.engine.nonogram.NonogramPuzzleEntry.serializer())
        assertKnownFields("blockescape_puzzles.json", com.quietgrid.engine.blockescape.BlockEscapePuzzleEntry.serializer())
        assertKnownFields("circuit_puzzles.json", com.quietgrid.engine.circuit.CircuitPuzzleEntry.serializer())
        assertKnownFields("links_puzzles.json", com.quietgrid.engine.links.LinksPuzzleEntry.serializer())
        assertKnownFields("wordswap_puzzles.json", com.quietgrid.engine.wordswap.WordSwapPuzzleEntry.serializer())
        assertKnownFields("hashi_puzzles.json", com.quietgrid.engine.hashi.HashiPuzzleEntry.serializer())
        listOf("easy", "medium", "hard", "expert", "halloween").forEach { suffix ->
            val file = if (suffix == "halloween") "arrowescape_halloween_puzzles.json" else "arrowescape_puzzles_$suffix.json"
            assertKnownFields(file, ArrowEscapePuzzleEntry.serializer())
        }
    }
}
