package com.quietgrid.app.games.arrowescape

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.data.AppSettings
import com.quietgrid.app.data.SettingsRepository
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.engine.arrowescape.ArrowEscapePieceData
import com.quietgrid.engine.arrowescape.ArrowEscapePuzzleEntry
import io.mockk.every
import io.mockk.mockk
import kotlin.test.assertNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okio.Buffer
import okio.Source
import org.junit.Assert.assertEquals
import org.junit.Test

private fun entry(id: String) = ArrowEscapePuzzleEntry(
    id = id,
    difficulty = "easy",
    rows = 1,
    cols = 2,
    pieces = listOf(ArrowEscapePieceData(cells = listOf(listOf(0, 0), listOf(0, 1)), headDirection = "right")),
)

private class FixtureFiles(private val assets: Map<String, List<ArrowEscapePuzzleEntry>>) : BundledFiles {
    override fun open(path: String): Source =
        Buffer().writeUtf8(Json.encodeToString(ListSerializer(ArrowEscapePuzzleEntry.serializer()), assets[path].orEmpty()))
}

class ArrowEscapeBankLookupTest {
    private val tierPuzzle = entry("ae-easy-1")
    private val halloweenPuzzle = entry("ae-halloween-1")
    private val files = FixtureFiles(
        mapOf(
            "arrowescape_puzzles_easy.json" to listOf(tierPuzzle),
            "arrowescape_halloween_puzzles.json" to listOf(halloweenPuzzle),
        ),
    )
    private val settingsRepository = mockk<SettingsRepository>(relaxed = true).also {
        every { it.settings } returns MutableStateFlow(AppSettings())
    }

    @Test
    fun `a tier puzzle id resolves from its tier bank`() = runBlocking {
        assertEquals(tierPuzzle, ArrowEscapeBankReader().puzzleById(files, Difficulty.EASY, tierPuzzle.id))
    }

    @Test
    fun `a halloween puzzle id resolves from the seasonal bank`() = runBlocking {
        assertEquals(halloweenPuzzle, ArrowEscapeBankReader().puzzleById(files, Difficulty.EASY, halloweenPuzzle.id))
    }

    @Test
    fun `an id in neither bank resolves to nothing`() = runBlocking {
        assertNull(ArrowEscapeBankReader().puzzleById(files, Difficulty.EASY, "ae-not-in-any-bank"))
    }

    @Test
    fun `a halloween session saved by id resumes`() = runBlocking {
        val adapter = ArrowEscapePuzzleAdapter(files, FakeHistoryStore(), settingsRepository, ArrowEscapeBankReader())
        val session = createArrowEscapeSession(halloweenPuzzle).copy(removedIndices = setOf(0))

        assertEquals(session, adapter.restoreSession(adapter.encode(session), 0.0))
    }
}
