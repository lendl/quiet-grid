package com.quietgrid.app.games.minesweeper

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.ActiveSessionEnvelope
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.session.LossReason
import com.quietgrid.app.testutil.FakeBadgeStore
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.app.testutil.FakeSessionStore
import com.quietgrid.app.testutil.FakeStatsStore
import com.quietgrid.app.ui.minesweeper.MinesweeperInputMode
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

class MinesweeperPlayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun singleMineBoardStore(): FakeSessionStore {
        val cells = List(3) { r ->
            List(3) { c ->
                MinesweeperCell(isMine = r == 0 && c == 0, adjacentMines = if (r <= 1 && c <= 1 && !(r == 0 && c == 0)) 1 else 0)
            }
        }
        val board = MinesweeperBoard(rows = 3, cols = 3, mines = 1, generated = true, cells = cells, status = MinesweeperStatus.PLAYING)
        val puzzle = MinesweeperPuzzle(difficulty = Difficulty.EASY.key, profileId = "test", rows = 3, cols = 3, mines = 1)
        return FakeSessionStore().apply {
            preload(
                ActiveSessionEnvelope(
                    gameId = GameId.MINESWEEPER.key,
                    elapsedSeconds = 0.0,
                    payload = Json.encodeToString(MinesweeperPersistedSession.serializer(), MinesweeperPersistedSession(puzzle, board)),
                ),
            )
        }
    }

    private fun resumedOnSingleMineBoard(store: FakeSessionStore = singleMineBoardStore()): MinesweeperPlayViewModel =
        MinesweeperPlayViewModel(store, FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = true)

    @Test
    fun `flag mode picked mid-puzzle is still picked after resuming`() {
        val store = singleMineBoardStore()
        resumedOnSingleMineBoard(store).selectInputMode(MinesweeperInputMode.FLAG)

        val resumed = resumedOnSingleMineBoard(store)

        assertEquals(MinesweeperInputMode.FLAG, resumed.inputMode)
    }

    @Test
    fun `a new puzzle starts in the start mode picked in settings`() {
        val viewModel = MinesweeperPlayViewModel(
            FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false },
            Difficulty.EASY, resume = false, startInputMode = { MinesweeperInputMode.FLAG },
        )

        assertEquals(MinesweeperInputMode.FLAG, viewModel.inputMode)
    }

    @Test
    fun `a resumed puzzle keeps its own mode over the start mode picked in settings`() {
        val viewModel = MinesweeperPlayViewModel(
            singleMineBoardStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false },
            Difficulty.EASY, resume = true, startInputMode = { MinesweeperInputMode.FLAG },
        )

        assertEquals(MinesweeperInputMode.REVEAL, viewModel.inputMode)
    }

    @Test
    fun `in flag mode a tap flags a cell before the first cell is revealed`() {
        val viewModel = MinesweeperPlayViewModel(FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false)
        viewModel.selectInputMode(MinesweeperInputMode.FLAG)

        viewModel.onCellPress(0, 0, longPress = false)

        assertEquals(MinesweeperCellState.FLAGGED, viewModel.session!!.board.cells[0][0].state)
    }

    @Test
    fun `in flag mode a tap flags a hidden cell`() {
        val viewModel = resumedOnSingleMineBoard()
        viewModel.selectInputMode(MinesweeperInputMode.FLAG)

        viewModel.onCellPress(2, 2, longPress = false)

        assertEquals(MinesweeperCellState.FLAGGED, viewModel.session!!.board.cells[2][2].state)
    }

    @Test
    fun `in flag mode a long press reveals a hidden cell`() {
        val viewModel = resumedOnSingleMineBoard()
        viewModel.selectInputMode(MinesweeperInputMode.FLAG)

        viewModel.onCellPress(1, 1, longPress = true)

        assertEquals(MinesweeperCellState.REVEALED, viewModel.session!!.board.cells[1][1].state)
    }

    @Test
    fun `starting fresh creates an ungenerated playable session with zero elapsed seconds`() {
        val viewModel = MinesweeperPlayViewModel(FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false)

        assertEquals(MinesweeperStatus.PLAYING, viewModel.session?.board?.status)
        assertFalse(viewModel.session!!.board.generated)
        assertEquals(0.0, viewModel.elapsedSeconds, 0.0)
    }

    @Test
    fun `with beta games enabled a fresh Expert session gets the beta Expert puzzle`() {
        val viewModel = MinesweeperPlayViewModel(
            FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false },
            Difficulty.EXPERT, resume = false, betaGamesEnabled = { true },
        )

        assertEquals(createMinesweeperPuzzle(Difficulty.EXPERT, betaGamesEnabled = true), viewModel.session?.puzzle)
    }

    @Test
    fun `flagging before the board is generated still flags the cell`() {
        val viewModel = MinesweeperPlayViewModel(FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false)

        viewModel.onToggleFlag(0, 0)

        assertEquals(MinesweeperCellState.FLAGGED, viewModel.session!!.board.cells[0][0].state)
    }

    @Test
    fun `revealing the first cell is always safe and generates the board`() {
        val viewModel = MinesweeperPlayViewModel(FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false)
        viewModel.generationDispatcher = mainDispatcherRule.dispatcher

        viewModel.onReveal(0, 0)

        val board = viewModel.session!!.board
        assertTrue(board.generated)
        assertEquals(MinesweeperStatus.PLAYING, board.status)
        assertEquals(MinesweeperCellState.REVEALED, board.cells[0][0].state)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `the first reveal deals the board in the background and ignores taps until it lands`() {
        val viewModel = MinesweeperPlayViewModel(FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EXPERT, resume = false)
        viewModel.generationDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)

        viewModel.onReveal(9, 5)
        assertFalse(viewModel.session!!.board.generated)

        viewModel.onToggleFlag(0, 0)
        viewModel.onReveal(17, 10)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        val board = viewModel.session!!.board
        assertTrue(board.generated)
        assertEquals(MinesweeperCellState.REVEALED, board.cells[9][5].state)
        assertNotEquals(MinesweeperCellState.FLAGGED, board.cells[0][0].state)
    }

    @Test
    fun `revealing an out-of-bounds cell leaves the session unchanged`() {
        val viewModel = MinesweeperPlayViewModel(FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false)
        viewModel.generationDispatcher = mainDispatcherRule.dispatcher
        val before = viewModel.session

        viewModel.onReveal(-1, -1)

        assertEquals(before, viewModel.session)
    }

    @Test
    fun `endPuzzle finalizes the session as an abandoned loss`() {
        val sessionStore = FakeSessionStore()
        val viewModel = MinesweeperPlayViewModel(sessionStore, FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false)
        val results = mutableListOf<MinesweeperResult>()
        val collectJob = CoroutineScope(mainDispatcherRule.dispatcher).launch { viewModel.result.collect { results.add(it) } }

        viewModel.endPuzzle()
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(500)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertTrue(sessionStore.cleared)
        assertEquals(LossReason.ABANDONED, results.single().lossReason)
        collectJob.cancel()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `toggling the hint computes asynchronously and ignores re-entrant taps while pending`() {
        val viewModel = MinesweeperPlayViewModel(FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false)
        viewModel.hintDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)

        viewModel.toggleNextMoveHint()
        assertTrue(viewModel.isComputingHint)
        assertNull(viewModel.nextMoveHint)

        viewModel.toggleNextMoveHint()
        assertTrue(viewModel.isComputingHint)

        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertFalse(viewModel.isComputingHint)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `revealing a cell while the hint is computing cancels it instead of applying a stale result`() {
        val viewModel = MinesweeperPlayViewModel(FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, Difficulty.EASY, resume = false)
        viewModel.hintDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)

        viewModel.toggleNextMoveHint()
        assertTrue(viewModel.isComputingHint)

        viewModel.onToggleFlag(0, 0)
        assertFalse(viewModel.isComputingHint)

        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertFalse(viewModel.isComputingHint)
        assertNull(viewModel.nextMoveHint)
    }
}
