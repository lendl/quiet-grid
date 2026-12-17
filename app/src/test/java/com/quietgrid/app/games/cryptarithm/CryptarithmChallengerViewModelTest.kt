package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.session.ChallengerResult
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.app.testutil.FakeStatsStore
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Rule
import org.junit.Test

class CryptarithmChallengerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val puzzles = FakeCryptarithmPuzzles(random = listOf(CRYPTARITHM_MEDIUM_ENTRY))

    private fun newViewModel() = CryptarithmChallengerViewModel(
        mockk<BundledFiles>(relaxed = true),
        FakeStatsStore(),
        FakeHistoryStore(),
        AppForeground { false },
        puzzles = puzzles,
    )

    private fun CryptarithmChallengerViewModel.enter(letter: Char, digit: Int) {
        onLetter(letter)
        onDigit(digit)
    }

    private fun CryptarithmChallengerViewModel.collectResults(): Pair<MutableList<ChallengerResult>, () -> Unit> {
        val results = mutableListOf<ChallengerResult>()
        val job = CoroutineScope(mainDispatcherRule.dispatcher).launch { result.collect { results.add(it) } }
        return results to { job.cancel() }
    }

    @Test
    fun `a false line costs a heart`() {
        val viewModel = newViewModel()

        viewModel.enter('D', 5)
        viewModel.enter('F', 7)

        assertEquals(CRYPTARITHM_CHALLENGER_CONFIG.startingLives - 1, viewModel.session?.livesRemaining)
    }

    @Test
    fun `losing the last heart ends the run as hearts exhausted`() {
        val viewModel = newViewModel()
        val (results, stop) = viewModel.collectResults()

        viewModel.enter('D', 5)
        viewModel.enter('F', 7)
        viewModel.enter('D', 6)
        viewModel.enter('D', 8)
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(500)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertEquals("hearts_exhausted", results.single().reason)
        stop()
    }

    @Test
    fun `a served puzzle ends the run as bank exhausted`() {
        val viewModel = newViewModel()
        val (results, stop) = viewModel.collectResults()

        viewModel.enter('D', 4)
        viewModel.enter('F', 7)
        viewModel.enter('K', 2)
        viewModel.enter('H', 1)
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(500)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertEquals("bank_exhausted", results.single().reason)
        stop()
    }
}
