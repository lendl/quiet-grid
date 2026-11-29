package com.quietgrid.app.games.blockescape

import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.journey.JourneySignals
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.engine.blockescape.BlockEscapeBlock
import com.quietgrid.engine.blockescape.BlockEscapePuzzleEntry
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private val PUZZLE = BlockEscapePuzzleEntry(
    id = "stop",
    difficulty = "medium",
    blocks = listOf(
        BlockEscapeBlock(2, 0, 2, true),
        BlockEscapeBlock(1, 2, 2, false),
        BlockEscapeBlock(2, 4, 3, false),
        BlockEscapeBlock(5, 3, 2, true),
        BlockEscapeBlock(0, 1, 3, true),
        BlockEscapeBlock(3, 2, 2, false),
        BlockEscapeBlock(4, 0, 2, true),
    ),
    minMoves = 5,
)

class BlockEscapeJourneyTest {

    private val adapter = BlockEscapePuzzleAdapter(
        mockk<BundledFiles>(relaxed = true),
        FakeHistoryStore(),
        FakeBlockEscapePuzzles(byId = mapOf((Difficulty.MEDIUM to "stop") to PUZZLE)),
    )

    @Test
    fun `journey start loads the stop puzzle by id`() {
        assertEquals(PUZZLE, runBlocking { adapter.journeySession(Difficulty.MEDIUM, "stop", 0) }?.puzzle)
        assertNull(runBlocking { adapter.journeySession(Difficulty.MEDIUM, "missing", 0) })
    }

    @Test
    fun `journey signals count hints only`() {
        val session = createBlockEscapeSession(PUZZLE).copy(hintsUsed = 2)
        assertEquals(JourneySignals(hintsUsed = 2, mistakes = 0), adapter.journeySignals(session))
    }
}