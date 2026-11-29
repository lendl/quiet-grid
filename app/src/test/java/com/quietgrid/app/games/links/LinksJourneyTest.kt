package com.quietgrid.app.games.links

import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.journey.JourneySignals
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.engine.links.LinksPuzzleEntry
import com.quietgrid.engine.links.linksEndpointsOf
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private val SOLUTION = listOf(listOf(0, 1, 2), listOf(3, 6, 7, 8, 5, 4))

private val PUZZLE = LinksPuzzleEntry(
    id = "stop",
    size = 3,
    difficulty = "medium",
    endpoints = linksEndpointsOf(SOLUTION),
    solution = SOLUTION,
)

class LinksJourneyTest {

    private val adapter = LinksPuzzleAdapter(
        mockk<BundledFiles>(relaxed = true),
        FakeHistoryStore(),
        FakeLinksPuzzles(byId = mapOf((Difficulty.MEDIUM to "stop") to PUZZLE)),
    )

    @Test
    fun `journey start loads the stop puzzle by id`() {
        assertEquals(PUZZLE, runBlocking { adapter.journeySession(Difficulty.MEDIUM, "stop", 0) }?.puzzle)
        assertNull(runBlocking { adapter.journeySession(Difficulty.MEDIUM, "missing", 0) })
    }

    @Test
    fun `journey signals count hints only`() {
        val session = createLinksSession(PUZZLE).copy(hintsUsed = 2)
        assertEquals(JourneySignals(hintsUsed = 2, mistakes = 0), adapter.journeySignals(session))
    }
}