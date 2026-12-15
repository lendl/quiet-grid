package com.quietgrid.app.games.starbattle

import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.journey.JourneyRequest
import com.quietgrid.app.core.journey.JourneySignals
import com.quietgrid.app.testutil.FakeBadgeStore
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.app.testutil.FakeJourneyStore
import com.quietgrid.app.testutil.FakeSessionStore
import com.quietgrid.app.testutil.FakeStatsStore
import com.quietgrid.engine.journey.GridTransform
import com.quietgrid.engine.starbattle.StarBattlePuzzleEntry
import com.quietgrid.engine.starbattle.findStarBattleHint
import com.quietgrid.engine.starbattle.transformed
import io.mockk.mockk
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private val JOURNEY_PUZZLE = StarBattlePuzzleEntry(
    id = "journey-test",
    size = 8,
    difficulty = "medium",
    k = 2,
    regions = "1111000013100024333322243733444477355444755556667555566677776666".chunked(8).map { row -> row.map { it.digitToInt() } },
    solution = listOf(listOf(4, 6), listOf(0, 2), listOf(4, 6), listOf(0, 2), listOf(5, 7), listOf(1, 3), listOf(5, 7), listOf(1, 3)),
)

class StarBattleJourneyTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val puzzles = FakeStarBattlePuzzles(random = listOf(JOURNEY_PUZZLE.copy(id = "random")), byId = mapOf((Difficulty.MEDIUM to "journey-test") to JOURNEY_PUZZLE))

    private fun newViewModel(journey: JourneyRequest? = null): StarBattlePlayViewModel = StarBattlePlayViewModel(
        mockk<BundledFiles>(relaxed = true), FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeJourneyStore(),
        FakeBadgeStore(),
        AppForeground { false }, MotionSettings { false }, Difficulty.MEDIUM, resume = false, journey = journey,
        puzzles = puzzles,
    ).also { it.hintDispatcher = mainDispatcherRule.dispatcher }

    private val adapter = StarBattlePuzzleAdapter(mockk<BundledFiles>(relaxed = true), FakeHistoryStore(), puzzles = puzzles)

    @Test
    fun `star battle hint counts once per shown hint and survives encode and restore`() {
        val viewModel = newViewModel()
        viewModel.toggleHint()
        assertNotNull(viewModel.hint)
        assertEquals(1, viewModel.session?.hintsUsed)

        viewModel.toggleHint()
        assertNull(viewModel.hint)
        assertEquals(1, viewModel.session?.hintsUsed)

        viewModel.toggleHint()
        assertEquals(2, viewModel.session?.hintsUsed)

        val session = assertNotNull(viewModel.session)
        assertEquals(2, runBlocking { adapter.restoreSession(adapter.encode(session), 0.0) }?.hintsUsed)
    }

    @Test
    fun `saved sessions from before hint counting restore with zero hints`() {
        val encoded = adapter.encode(createStarBattleSession(JOURNEY_PUZZLE)).replace(",\"hintsUsed\":0", "")
        assertEquals(0, runBlocking { adapter.restoreSession(encoded, 0.0) }?.hintsUsed)
    }

    @Test
    fun `a move on the board hides the hint`() {
        val viewModel = newViewModel()
        viewModel.toggleHint()
        assertNotNull(viewModel.hint)

        viewModel.onCellTap(0, 0)

        assertNull(viewModel.hint)
    }

    @Test
    fun `hint on a transformed session is the hint for the transformed board`() {
        val viewModel = newViewModel(JourneyRequest("journey-test", "journey-test", GridTransform.MIRROR_V.id))
        viewModel.toggleHint()
        val mirrored = JOURNEY_PUZZLE.transformed(GridTransform.MIRROR_V)
        assertEquals(findStarBattleHint(mirrored, emptySet(), emptySet()), viewModel.hint)
    }

    @Test
    fun `star battle signals count hints`() {
        val session = createStarBattleSession(JOURNEY_PUZZLE).copy(hintsUsed = 2)
        assertEquals(JourneySignals(hintsUsed = 2, mistakes = 0), adapter.journeySignals(session))
    }

    @Test
    fun `journey start loads the stop puzzle by id`() {
        assertEquals("journey-test", newViewModel(JourneyRequest("journey-test", "journey-test", 0)).session?.puzzle?.id)
        assertEquals("random", newViewModel().session?.puzzle?.id)
    }

    @Test
    fun `journey session with a transform rotates regions and solution`() {
        val viewModel = newViewModel(JourneyRequest("journey-test", "journey-test", GridTransform.ROTATE_90.id))
        val expected = JOURNEY_PUZZLE.transformed(GridTransform.ROTATE_90)
        assertEquals(expected.regions, viewModel.session?.puzzle?.regions)
        assertEquals(expected.solution, viewModel.session?.puzzle?.solution)
    }

    @Test
    fun `star battle signals count lost lives as mistakes`() {
        val session = createStarBattleSession(JOURNEY_PUZZLE).copy(lives = STARBATTLE_STARTING_LIVES - 1)
        assertEquals(JourneySignals(hintsUsed = 0, mistakes = 1), adapter.journeySignals(session))
    }
}
