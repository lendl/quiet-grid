package com.quietgrid.app.games.hexminesweeper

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
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test

class HexMinesweeperPlayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun singleMineBoardStore(): FakeSessionStore {
        val mines = BooleanArray(9) { it == 0 }
        val board = hexMinesweeperBoardFromMines(3, 3, mines)
        val puzzle = HexMinesweeperPuzzle(difficulty = Difficulty.EASY.key, rows = 3, cols = 3, mines = 1)
        return FakeSessionStore().apply {
            preload(
                ActiveSessionEnvelope(
                    gameId = GameId.HEXMINESWEEPER.key,
                    elapsedSeconds = 0.0,
                    payload = Json.encodeToString(HexMinesweeperPersistedSession.serializer(), HexMinesweeperPersistedSession(puzzle, board)),
                ),
            )
        }
    }

    private fun viewModel(store: FakeSessionStore = FakeSessionStore(), difficulty: Difficulty = Difficulty.EASY, resume: Boolean = false) =
        HexMinesweeperPlayViewModel(store, FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false }, difficulty, resume)

    private fun HexMinesweeperPlayViewModel.board(): HexMinesweeperBoard = assertNotNull(session).board

    @Test
    fun `flag mode picked mid-puzzle is still picked after resuming`() {
        val store = singleMineBoardStore()
        viewModel(store, resume = true).selectInputMode(MinesweeperInputMode.FLAG)

        val resumed = viewModel(store, resume = true)

        assertEquals(MinesweeperInputMode.FLAG, resumed.inputMode)
    }

    @Test
    fun `a new puzzle starts in the start mode picked in settings`() {
        val viewModel = HexMinesweeperPlayViewModel(
            FakeSessionStore(), FakeStatsStore(), FakeHistoryStore(), FakeBadgeStore(), AppForeground { false }, MotionSettings { false },
            Difficulty.EASY, resume = false, startInputMode = { MinesweeperInputMode.FLAG },
        )

        assertEquals(MinesweeperInputMode.FLAG, viewModel.inputMode)
    }

    @Test
    fun `in flag mode a tap flags a hidden cell`() {
        val viewModel = viewModel(singleMineBoardStore(), resume = true)
        viewModel.selectInputMode(MinesweeperInputMode.FLAG)

        viewModel.onCellPress(2, 2, longPress = false)

        assertEquals(HexMinesweeperCellState.FLAGGED, viewModel.board().cells[2][2].state)
    }

    @Test
    fun `in flag mode a long press reveals a hidden cell`() {
        val viewModel = viewModel(singleMineBoardStore(), resume = true)
        viewModel.selectInputMode(MinesweeperInputMode.FLAG)

        viewModel.onCellPress(1, 1, longPress = true)

        assertEquals(HexMinesweeperCellState.REVEALED, viewModel.board().cells[1][1].state)
    }

    @Test
    fun `starting fresh creates an undealt playable session`() {
        val viewModel = viewModel()

        assertEquals(HexMinesweeperStatus.PLAYING, viewModel.board().status)
        assertFalse(viewModel.board().generated)
    }

    @Test
    fun `revealing the first cell is safe and deals the board`() {
        val viewModel = viewModel()
        viewModel.generationDispatcher = mainDispatcherRule.dispatcher

        viewModel.onReveal(0, 0)

        val board = viewModel.board()
        assertTrue(board.generated)
        assertEquals(HexMinesweeperStatus.PLAYING, board.status)
        assertEquals(HexMinesweeperCellState.REVEALED, board.cells[0][0].state)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `the first reveal deals the board in the background and ignores taps until it lands`() {
        val viewModel = viewModel()
        viewModel.generationDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)

        viewModel.onReveal(5, 5)
        assertFalse(viewModel.board().generated)

        viewModel.onToggleFlag(0, 0)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        val board = viewModel.board()
        assertTrue(board.generated)
        assertEquals(HexMinesweeperCellState.REVEALED, board.cells[5][5].state)
        assertNotEquals(HexMinesweeperCellState.FLAGGED, board.cells[0][0].state)
    }

    @Test
    fun `endPuzzle finalizes the session as an abandoned loss`() {
        val sessionStore = FakeSessionStore()
        val viewModel = viewModel(sessionStore)
        val results = mutableListOf<HexMinesweeperResult>()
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
    fun `a hint on the resumed board lands once computed`() {
        val viewModel = viewModel(singleMineBoardStore(), resume = true)
        viewModel.hintDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)

        viewModel.toggleHint()
        assertTrue(viewModel.isComputingHint)
        assertNull(viewModel.hint)

        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertFalse(viewModel.isComputingHint)
        assertNotNull(viewModel.hint)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `flagging a cell while the hint is computing drops the stale hint`() {
        val viewModel = viewModel()
        viewModel.hintDispatcher = StandardTestDispatcher(mainDispatcherRule.dispatcher.scheduler)

        viewModel.toggleHint()
        viewModel.onToggleFlag(0, 0)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertFalse(viewModel.isComputingHint)
        assertNull(viewModel.hint)
    }
}
