package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.journey.JourneySignals
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.engine.cryptarithm.cryptarithmForm
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.junit.Test

class CryptarithmJourneyTest {

    private val puzzles = FakeCryptarithmPuzzles(
        byId = mapOf((Difficulty.MEDIUM to CRYPTARITHM_MEDIUM_ENTRY.id) to CRYPTARITHM_MEDIUM_ENTRY),
    )

    private val adapter = CryptarithmPuzzleAdapter(mockk<BundledFiles>(relaxed = true), FakeHistoryStore(), puzzles)

    @Test
    fun `journey start loads the stop in its replay form`() {
        val session = runBlocking { adapter.journeySession(Difficulty.MEDIUM, CRYPTARITHM_MEDIUM_ENTRY.id, 3) }

        assertEquals(cryptarithmForm(CRYPTARITHM_MEDIUM_ENTRY, 3), session?.entry)
    }

    @Test
    fun `journey signals count hints and mistakes`() {
        val session = createCryptarithmSession(CRYPTARITHM_MEDIUM_ENTRY).copy(hintsUsed = 2, mistakes = 1)

        assertEquals(JourneySignals(hintsUsed = 2, mistakes = 1), adapter.journeySignals(session))
    }
}
