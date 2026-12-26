package com.quietgrid.app.games.nonogram

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.session.LossReason
import com.quietgrid.app.testutil.FakeBadgeStore
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.app.testutil.FakeJourneyStore
import com.quietgrid.app.testutil.FakeSessionStore
import com.quietgrid.app.testutil.FakeStatsStore
import com.quietgrid.engine.nonogram.NonogramPuzzleEntry
import io.mockk.mockk
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NonogramPlayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val puzzleEntry = NonogramPuzzleEntry(
        id = "test-nonogram",
        difficulty = Difficulty.EASY.key,
        rows = 1,
        cols = 1,
        solution = listOf(listOf(true)),
    )

    private val puzzles = FakeNonogramPuzzles(random = listOf(puzzleEntry))

    private fun newViewModel(sessionStore: FakeSessionStore = FakeSessionStore(), statsStore: FakeStatsStore = FakeStatsStore()) =
        NonogramPlayViewModel(mockk<BundledFiles>(relaxed = true), sessionStore, statsStore, FakeHistoryStore(), FakeJourneyStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false, journey = null, puzzles = puzzles)

    private val twoLineEntry = NonogramPuzzleEntry(
        id = "two-line-nonogram",
        difficulty = Difficulty.EASY.key,
        rows = 2,
        cols = 3,
        solution = listOf(listOf(true, true, false), listOf(true, false, false)),
    )

    private fun twoLineViewModel(sessionStore: FakeSessionStore, resume: Boolean) = NonogramPlayViewModel(
        mockk<BundledFiles>(relaxed = true), sessionStore, FakeStatsStore(), FakeHistoryStore(), FakeJourneyStore(), FakeBadgeStore(),
        AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = resume, journey = null,
        puzzles = FakeNonogramPuzzles(random = listOf(twoLineEntry)),
    )

    @Test
    fun `cross mode picked mid-puzzle is still picked after resuming`() {
        val store = FakeSessionStore()
        val first = twoLineViewModel(store, resume = false)
        first.onCellTap(0, 0)
        first.selectInputMode(NonogramInputMode.CROSS)

        val resumed = twoLineViewModel(store, resume = true)

        assertEquals(NonogramInputMode.CROSS, resumed.inputMode)
    }

    @Test
    fun `undo keeps the picked input mode`() {
        val viewModel = twoLineViewModel(FakeSessionStore(), resume = false)
        viewModel.onCellTap(0, 0)
        viewModel.selectInputMode(NonogramInputMode.CROSS)

        viewModel.onUndo()

        assertEquals(NonogramInputMode.CROSS, viewModel.inputMode)
    }

    @Test
    fun `starting fresh loads the mocked puzzle with an empty board`() {
        val viewModel = newViewModel()

        assertNull(viewModel.session?.board?.get(0)?.get(0))
        assertEquals(listOf(listOf(true)), viewModel.session?.solution)
    }

    @Test
    fun `filling the only cell wins the puzzle`() {
        val sessionStore = FakeSessionStore()
        val viewModel = newViewModel(sessionStore)
        val results = mutableListOf<NonogramResult>()
        val collectJob = CoroutineScope(mainDispatcherRule.dispatcher).launch { viewModel.result.collect { results.add(it) } }

        viewModel.onCellTap(0, 0)
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(500)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertTrue(sessionStore.cleared)
        assertEquals(1, results.size)
        assertEquals(true, results.single().solved)
        collectJob.cancel()
    }

    @Test
    fun `endPuzzle finalizes the session as an abandoned loss`() {
        val sessionStore = FakeSessionStore()
        val viewModel = newViewModel(sessionStore)
        val results = mutableListOf<NonogramResult>()
        val collectJob = CoroutineScope(mainDispatcherRule.dispatcher).launch { viewModel.result.collect { results.add(it) } }

        viewModel.endPuzzle()
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(500)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertTrue(sessionStore.cleared)
        assertEquals(LossReason.ABANDONED, results.single().lossReason)
        collectJob.cancel()
    }

    @Test
    fun `ending the puzzle hands the left-off board to the analyzer`() {
        val viewModel = twoLineViewModel(FakeSessionStore(), resume = false)
        val results = mutableListOf<NonogramResult>()
        val collectJob = CoroutineScope(mainDispatcherRule.dispatcher).launch { viewModel.result.collect { results.add(it) } }
        viewModel.onCellTap(0, 0)

        viewModel.endPuzzle()
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(500)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        val snapshot = assertNotNull(results.single().analyzerSnapshot)
        val decoded = Json { ignoreUnknownKeys = true }.decodeFromString<NonogramPersistedSession>(snapshot)
        assertEquals(listOf(1, null, null, null, null, null), decoded.board)
        collectJob.cancel()
    }

    @Test
    fun `undo is unavailable on a fresh puzzle`() {
        val viewModel = newViewModel()

        assertFalse(viewModel.canUndo)
    }

    @Test
    fun `one undo after a drag that finished a line removes the run and its auto crosses`() {
        val entry = NonogramPuzzleEntry(
            id = "undo-nonogram",
            difficulty = Difficulty.EASY.key,
            rows = 2,
            cols = 3,
            solution = listOf(listOf(true, true, false), listOf(true, false, false)),
        )
        val viewModel = NonogramPlayViewModel(
            mockk<BundledFiles>(relaxed = true), FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeJourneyStore(), FakeBadgeStore(),
            AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false, journey = null,
            puzzles = FakeNonogramPuzzles(random = listOf(entry)),
        )
        val fresh = viewModel.session?.board

        viewModel.onDragPaint(listOf(0 to 0, 0 to 1))
        assertEquals(listOf(1, 1, 0), viewModel.session?.board?.get(0))

        viewModel.onUndo()

        assertEquals(fresh, viewModel.session?.board)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `toggling the hint computes asynchronously and ignores re-entrant taps while pending`() {
        val viewModel = newViewModel()
        viewModel.hintDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)

        viewModel.toggleNextMoveHint()
        assertTrue(viewModel.isComputingHint)
        assertTrue(viewModel.nextMoveHintActive)
        assertNull(viewModel.nextMoveHint)

        viewModel.toggleNextMoveHint()
        assertTrue(viewModel.isComputingHint)

        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertFalse(viewModel.isComputingHint)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `tapping a cell while the hint is computing cancels it instead of applying a stale result`() {
        val viewModel = newViewModel()
        viewModel.hintDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)

        viewModel.toggleNextMoveHint()
        assertTrue(viewModel.isComputingHint)

        viewModel.onCellTap(0, 0)
        assertFalse(viewModel.isComputingHint)
        assertFalse(viewModel.nextMoveHintActive)

        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertFalse(viewModel.isComputingHint)
        assertNull(viewModel.nextMoveHint)
    }
}
