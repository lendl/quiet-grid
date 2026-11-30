package com.quietgrid.app.ui.crash

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.ActiveSessionEnvelope
import com.quietgrid.app.platform.CrashRecorder
import com.quietgrid.app.platform.CrashReport
import com.quietgrid.app.platform.ShareSheet
import com.quietgrid.app.testutil.FakeSessionStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeCrashRecorder(var pending: CrashReport? = null) : CrashRecorder {
    var startupFinished = false
        private set

    override fun pendingCrash(): CrashReport? = pending
    override fun clearPendingCrash() {
        pending = null
    }
    override fun setCurrentScreen(name: String, inPuzzle: Boolean) = Unit
    override fun markStartupFinished() {
        startupFinished = true
    }
}

private class FakeShareSheet : ShareSheet {
    val shared = mutableListOf<String>()
    override fun shareText(text: String, chooserTitle: String) {
        shared += text
    }
}

class CrashReportViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val savedPuzzle = ActiveSessionEnvelope(gameId = GameId.SUDOKU.key, elapsedSeconds = 12.0, payload = "{}")

    private fun viewModel(recorder: FakeCrashRecorder, store: FakeSessionStore = FakeSessionStore(), share: FakeShareSheet = FakeShareSheet()) =
        CrashReportViewModel(recorder, store, share, mainDispatcherRule.dispatcher)

    @Test
    fun `no pending crash shows no prompt`() {
        val viewModel = viewModel(FakeCrashRecorder())

        assertTrue("the check should finish", viewModel.checked)
        assertNull(viewModel.prompt)
    }

    @Test
    fun `a crash with a saved puzzle says the puzzle was kept`() {
        val store = FakeSessionStore().apply { preload(savedPuzzle) }
        val viewModel = viewModel(FakeCrashRecorder(CrashReport("trace", inPuzzle = true, startupCrashesInARow = 0)), store)

        assertEquals(CrashProgress.KEPT, viewModel.prompt?.progress)
    }

    @Test
    fun `a crash during a puzzle without a saved puzzle says the puzzle was lost`() {
        val viewModel = viewModel(FakeCrashRecorder(CrashReport("trace", inPuzzle = true, startupCrashesInARow = 0)))

        assertEquals(CrashProgress.LOST, viewModel.prompt?.progress)
    }

    @Test
    fun `two startup crashes in a row offer to start fresh`() {
        val viewModel = viewModel(FakeCrashRecorder(CrashReport("trace", inPuzzle = false, startupCrashesInARow = 2)))

        assertEquals(true, viewModel.prompt?.startupLoop)
    }

    @Test
    fun `sending the report shares its text and clears the crash`() {
        val recorder = FakeCrashRecorder(CrashReport("the trace", inPuzzle = false, startupCrashesInARow = 0))
        val share = FakeShareSheet()
        val viewModel = viewModel(recorder, share = share)

        viewModel.sendReport("Send crash report")

        assertEquals(listOf("the trace"), share.shared)
        assertNull(recorder.pending)
        assertNull(viewModel.prompt)
    }

    @Test
    fun `starting fresh clears the saved puzzle and the crash`() {
        val recorder = FakeCrashRecorder(CrashReport("trace", inPuzzle = false, startupCrashesInARow = 2))
        val store = FakeSessionStore().apply { preload(savedPuzzle) }
        val viewModel = viewModel(recorder, store)

        viewModel.startFresh()

        assertTrue("the saved puzzle should be cleared", store.cleared)
        assertNull(recorder.pending)
    }

    @Test
    fun `startup counts as finished only after the grace period`() {
        val recorder = FakeCrashRecorder()
        val viewModel = viewModel(recorder)

        viewModel.onAppShown()
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(STARTUP_GRACE_MS - 1)
        assertFalse("startup should not be finished yet", recorder.startupFinished)
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(2)

        assertTrue("startup should be finished", recorder.startupFinished)
    }
}
