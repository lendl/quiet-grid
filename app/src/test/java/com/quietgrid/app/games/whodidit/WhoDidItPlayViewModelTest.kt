package com.quietgrid.app.games.whodidit

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.ActiveSessionEnvelope
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.app.testutil.FakeSessionStore
import com.quietgrid.app.testutil.FakeStatsStore
import com.quietgrid.engine.whodidit.WhoDidItPuzzleEntry
import com.quietgrid.engine.whodidit.WhoDidItRef
import com.quietgrid.engine.whodidit.paired
import com.quietgrid.engine.whodidit.whoDidItCategoryPairs
import io.mockk.mockk
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class WhoDidItPlayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val easyPuzzle = whoDidItSample("easy")

    private val puzzles = FakeWhoDidItPuzzles(random = listOf(easyPuzzle))

    private fun newViewModel(
        difficulty: Difficulty = Difficulty.EASY,
        resume: Boolean = false,
        sessionStore: FakeSessionStore = FakeSessionStore(),
    ) = WhoDidItPlayViewModel(
        mockk<BundledFiles>(relaxed = true),
        sessionStore,
        FakeStatsStore(),
        FakeHistoryStore(),
        AppForeground { false }, MotionSettings { false }, difficulty,
        resume,
        null,
        puzzles = puzzles,
    ).also { it.hintDispatcher = mainDispatcherRule.dispatcher }

    private fun WhoDidItPlayViewModel.showHint() {
        toggleHint()
        mainDispatcherRule.dispatcher.scheduler.runCurrent()
    }

    private fun pairedColumn(puzzle: WhoDidItPuzzleEntry, block: Int, row: Int): Int {
        val (rowCategory, colCategory) = whoDidItCategoryPairs(puzzle.categories.size)[block]
        return (0 until puzzle.size).first { puzzle.paired(WhoDidItRef(rowCategory, row), WhoDidItRef(colCategory, it)) }
    }

    private fun completeWrongSession(puzzle: WhoDidItPuzzleEntry): WhoDidItSession {
        val fresh = createWhoDidItSession(puzzle)
        val blocks = fresh.blocks.mapIndexed { b, block ->
            val columns = block.indices.map { pairedColumn(puzzle, b, it) }
            val shown = if (b == 0) listOf(columns[1], columns[0]) + columns.drop(2) else columns
            block.indices.map { r ->
                block.indices.map { c -> if (shown[r] == c) WhoDidItCellMark.O else WhoDidItCellMark.AUTO_X }
            }
        }
        return fresh.copy(blocks = blocks)
    }

    private val match = pairedColumn(easyPuzzle, 0, 0)
    private val wrongForRowOne = (0 until easyPuzzle.size).first { it != match && it != pairedColumn(easyPuzzle, 0, 1) }

    private fun viewModelWithHintAfterMarks(): WhoDidItPlayViewModel = newViewModel().apply {
        onCellTap(0, 0, match)
        onCellTap(0, 0, match)
        onCellTap(0, 1, wrongForRowOne)
        showHint()
    }

    private fun WhoDidItPlayViewModel.blocks() = assertNotNull(session).blocks

    @Test
    fun `tapping an auto-crossed cell keeps the hint`() {
        val viewModel = viewModelWithHintAfterMarks()
        val autoCrossed = (0 until easyPuzzle.size).first { it != match }
        val before = assertNotNull(viewModel.hint)

        viewModel.onCellTap(0, 0, autoCrossed)

        assertEquals(WhoDidItCellMark.AUTO_X, viewModel.blocks()[0][0][autoCrossed])
        assertEquals(before, viewModel.hint)
    }

    @Test
    fun `a rejected wrong pick keeps the hint and the mark`() {
        val viewModel = viewModelWithHintAfterMarks()
        val before = assertNotNull(viewModel.hint)

        viewModel.onCellTap(0, 1, wrongForRowOne)

        assertEquals(WhoDidItCellMark.X, viewModel.blocks()[0][1][wrongForRowOne])
        assertTrue(viewModel.wrongPickEvent != null, "wrong pick event")
        assertEquals(before, viewModel.hint)
    }

    @Test
    fun `marking an empty cell clears the hint`() {
        val viewModel = viewModelWithHintAfterMarks()
        val empty = viewModel.blocks()[1][0].indexOf(WhoDidItCellMark.EMPTY)

        viewModel.onCellTap(1, 0, empty)

        assertNull(viewModel.hint)
    }

    private fun restoredCompleteWrongBoard(): WhoDidItPlayViewModel {
        val puzzle = whoDidItSample("hard")
        val wrong = completeWrongSession(puzzle)
        val payload = Json.encodeToString(
            WhoDidItPersistedSession.serializer(),
            WhoDidItPersistedSession(puzzle, encodeWhoDidItMarks(wrong.blocks), WhoDidItStatus.PLAYING.name),
        )
        val sessionStore = FakeSessionStore().apply {
            preload(ActiveSessionEnvelope(gameId = GameId.WHODIDIT.key, elapsedSeconds = 12.0, payload = payload))
        }
        return newViewModel(difficulty = Difficulty.HARD, resume = true, sessionStore = sessionStore)
    }

    @Test
    fun `a restored complete wrong board shows not quite`() {
        assertTrue(restoredCompleteWrongBoard().showNotQuite)
    }

    @Test
    fun `undoing a change on a complete wrong board shows not quite again`() {
        val viewModel = restoredCompleteWrongBoard()
        viewModel.onCellTap(0, 0, viewModel.blocks()[0][0].indexOf(WhoDidItCellMark.O))

        viewModel.onUndo()

        assertTrue(viewModel.showNotQuite)
    }
}
