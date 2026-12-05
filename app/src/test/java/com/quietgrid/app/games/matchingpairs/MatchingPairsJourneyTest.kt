package com.quietgrid.app.games.matchingpairs

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.journey.JourneySignals
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.engine.journey.GridTransform
import com.quietgrid.engine.matchingpairs.transformed
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking

class MatchingPairsJourneyTest {
    private val stop = twoPairBoard("stop", "medium")

    private val adapter = MatchingPairsPuzzleAdapter(
        mockk<BundledFiles>(relaxed = true),
        FakeHistoryStore(),
        FakeMatchingPairsPuzzles(byId = mapOf((Difficulty.MEDIUM to "stop") to stop)),
    )

    @Test
    fun `journey start loads the stop puzzle by id with its transform`() {
        val session = assertNotNull(runBlocking { adapter.journeySession(Difficulty.MEDIUM, "stop", GridTransform.MIRROR_H.id) })
        assertEquals("stop", session.puzzle.id)
        assertEquals(stop.transformed(GridTransform.MIRROR_H).layout, session.puzzle.layout)
        assertEquals(session.puzzle.layout, session.play.layout)
    }

    @Test
    fun `a missing stop gives no session`() {
        assertNull(runBlocking { adapter.journeySession(Difficulty.MEDIUM, "missing", 0) })
    }

    @Test
    fun `journey signals count mistakes`() {
        val session = createMatchingPairsSession(stop).let { it.copy(play = it.play.copy(mistakes = 2)) }
        assertEquals(JourneySignals(hintsUsed = 0, mistakes = 2), adapter.journeySignals(session))
    }
}
