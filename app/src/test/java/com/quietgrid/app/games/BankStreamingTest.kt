package com.quietgrid.app.games

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.games.arrowescape.ArrowEscapeIndexEntry
import com.quietgrid.app.games.arrowescape.decodeArrowEscapeEntry
import com.quietgrid.app.games.arrowescape.decodeArrowEscapeIndex
import com.quietgrid.app.games.wordsearch.decodeWordSearchPool
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import com.quietgrid.engine.wordsearch.WSCellRef
import com.quietgrid.engine.wordsearch.WSHiddenWord
import com.quietgrid.engine.wordsearch.WSWordEntry
import com.quietgrid.engine.wordsearch.WordSearchBankEntry
import com.quietgrid.engine.wordsearch.WordSearchPuzzleEntry
import com.quietgrid.engine.wordsearch.toBankEntry
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Test

private fun cells(vararg pairs: Pair<Int, Int>) = pairs.map { (row, col) -> WSCellRef(row, col) }

private fun wordSearchBankEntry(id: String, locale: String): WordSearchBankEntry = WordSearchPuzzleEntry(
    id = id,
    difficulty = "easy",
    rows = 3,
    cols = 3,
    themeId = "animals",
    grid = listOf(listOf("C", "A", "T"), listOf("O", "R", "O"), listOf("W", "X", "A")),
    words = listOf(
        WSWordEntry("1", "CAT", cells(0 to 0, 0 to 1, 0 to 2)),
        WSWordEntry("2", "COW", cells(0 to 0, 1 to 0, 2 to 0)),
        WSWordEntry("3", "ARC", cells(2 to 2, 1 to 1, 0 to 0)),
    ),
    hiddenWord = WSHiddenWord("OX", "animals", cells(1 to 2, 2 to 1)),
    locale = locale,
).toBankEntry()

private fun wordSearchBank(vararg entries: WordSearchBankEntry): () -> Buffer = {
    Buffer().writeUtf8(Json.encodeToString(ListSerializer(WordSearchBankEntry.serializer()), entries.toList()))
}

private fun arrowEscapeEntry(id: String, difficulty: String, rating: Int? = null) =
    ArrowEscapePuzzleEntry(id = id, difficulty = difficulty, rows = 2, cols = 2, pieces = emptyList(), rating = rating)

private fun arrowEscapeBank(vararg entries: ArrowEscapePuzzleEntry): Buffer =
    Buffer().writeUtf8(Json.encodeToString(ListSerializer(ArrowEscapePuzzleEntry.serializer()), entries.toList()))

class BankStreamingTest {

    @Test
    fun `word search pool keeps only the requested locale`() {
        val open = wordSearchBank(wordSearchBankEntry("en-1", "en"), wordSearchBankEntry("nl-1", "nl"), wordSearchBankEntry("nl-2", "nl"))

        assertEquals(listOf("nl-1", "nl-2"), decodeWordSearchPool(open, "nl", "easy").map { it.id })
    }

    @Test
    fun `word search pool falls back to english when the locale has no puzzles`() {
        val open = wordSearchBank(wordSearchBankEntry("en-1", "en"), wordSearchBankEntry("nl-1", "nl"))

        assertEquals(listOf("en-1"), decodeWordSearchPool(open, "fr", "easy").map { it.id })
    }

    @Test
    fun `word search pool falls back to every puzzle when neither the locale nor english exists`() {
        val open = wordSearchBank(wordSearchBankEntry("nl-1", "nl"), wordSearchBankEntry("de-1", "de"))

        assertEquals(listOf("nl-1", "de-1"), decodeWordSearchPool(open, "fr", "easy").map { it.id })
    }

    @Test
    fun `arrow escape index lists only the requested tier with its ratings`() {
        val bank = arrowEscapeBank(arrowEscapeEntry("a", "easy", 10), arrowEscapeEntry("b", "hard", 30), arrowEscapeEntry("c", "easy"))

        assertEquals(
            listOf(ArrowEscapeIndexEntry("a", "easy", 10), ArrowEscapeIndexEntry("c", "easy", null)),
            decodeArrowEscapeIndex(bank, Difficulty.EASY),
        )
    }

    @Test
    fun `arrow escape entry lookup needs both the id and the tier to match`() {
        val wanted = arrowEscapeEntry("a", "hard")
        val bank = arrowEscapeBank(arrowEscapeEntry("a", "easy"), wanted)

        assertEquals(wanted, decodeArrowEscapeEntry(bank, Difficulty.HARD, "a"))
    }
}
