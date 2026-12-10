package com.quietgrid.app.games.hashi

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.journey.JourneySignals
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.engine.hashi.HashiBridge
import com.quietgrid.engine.hashi.HashiIsland
import com.quietgrid.engine.hashi.HashiPuzzleEntry
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import org.junit.Test

private val PUZZLE = HashiPuzzleEntry(
    id = "stop",
    rows = 3,
    cols = 3,
    difficulty = "medium",
    islands = listOf(HashiIsland(0, 0, 1), HashiIsland(0, 2, 1), HashiIsland(2, 0, 2), HashiIsland(2, 2, 2)),
    solution = listOf(HashiBridge(0, 2, 1), HashiBridge(1, 3, 1), HashiBridge(2, 3, 1)),
)

class HashiJourneyTest {

    private val adapter = HashiPuzzleAdapter(
        mockk<BundledFiles>(relaxed = true),
        FakeHistoryStore(),
        FakeHashiPuzzles(byId = mapOf((Difficulty.MEDIUM to "stop") to PUZZLE)),
    )

    @Test
    fun `journey start loads the stop puzzle by id`() {
        assertEquals(PUZZLE, runBlocking { adapter.journeySession(Difficulty.MEDIUM, "stop", 0) }?.puzzle)
    }

    @Test
    fun `journey start with an unknown id gives no session`() {
        assertNull(runBlocking { adapter.journeySession(Difficulty.MEDIUM, "missing", 0) })
    }

    @Test
    fun `journey signals count hints only`() {
        val session = createHashiSession(PUZZLE).copy(hintsUsed = 2)
        assertEquals(JourneySignals(hintsUsed = 2, mistakes = 0), adapter.journeySignals(session))
    }

    @Test
    fun `an easy score loses ten points a second and a thousand per hint`() {
        assertEquals(8_400, hashiScore(Difficulty.EASY, hintsUsed = 1, elapsedSeconds = 60))
    }

    @Test
    fun `an expert score loses three points a second`() {
        assertEquals(9_820, hashiScore(Difficulty.EXPERT, hintsUsed = 0, elapsedSeconds = 60))
    }
}
