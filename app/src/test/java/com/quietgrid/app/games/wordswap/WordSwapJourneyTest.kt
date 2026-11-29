package com.quietgrid.app.games.wordswap

import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.journey.JourneySignals
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.engine.wordswap.WordSwapPuzzleEntry
import com.quietgrid.engine.wordswap.wordSwapLineSlots
import com.quietgrid.engine.wordswap.wordSwapMinSwaps
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val SOLUTION = "bat" + "a.o" + "dog"
private const val START = "tab" + "o.a" + "dgo"

private val PUZZLE = WordSwapPuzzleEntry(
    id = "stop",
    difficulty = "medium",
    rows = 3,
    cols = 3,
    solution = SOLUTION,
    start = START,
    slots = wordSwapLineSlots(SOLUTION, 3, 3),
    minSwaps = wordSwapMinSwaps(START, SOLUTION),
)

class WordSwapJourneyTest {

    private val puzzles = FakeWordSwapPuzzles(
        randomByLocale = mapOf(("nl" to Difficulty.MEDIUM) to PUZZLE),
        byId = mapOf((Difficulty.MEDIUM to "stop") to PUZZLE),
    )

    private val adapter = WordSwapPuzzleAdapter(mockk<BundledFiles>(relaxed = true), FakeHistoryStore(), puzzles) { "nl" }

    @Test
    fun `journey start loads the stop puzzle by id`() {
        assertEquals(PUZZLE, runBlocking { adapter.journeySession(Difficulty.MEDIUM, "stop", 0) }?.puzzle)
        assertNull(runBlocking { adapter.journeySession(Difficulty.MEDIUM, "missing", 0) })
    }

    @Test
    fun `fresh puzzle comes from the puzzle language bank`() {
        assertEquals(PUZZLE, runBlocking { adapter.freshSession(Difficulty.MEDIUM) }?.puzzle)
    }

    @Test
    fun `journey signals count hints only`() {
        val session = createWordSwapSession(PUZZLE).copy(hintsUsed = 2)
        assertEquals(JourneySignals(hintsUsed = 2, mistakes = 0), adapter.journeySignals(session))
    }
}