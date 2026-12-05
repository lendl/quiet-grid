package com.quietgrid.app.games.matchingpairs

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.session.ChallengerResult
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.app.testutil.FakeStatsStore
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import org.junit.Rule

@OptIn(ExperimentalCoroutinesApi::class)
class MatchingPairsChallengerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun newViewModel(puzzles: FakeMatchingPairsPuzzles) = MatchingPairsChallengerViewModel(
        mockk<BundledFiles>(relaxed = true),
        FakeStatsStore(),
        FakeHistoryStore(),
        AppForeground { false },
        puzzles,
    )

    private fun MatchingPairsChallengerViewModel.solveTwoPairBoard() = listOf(0, 3, 1, 2).forEach(::onCardTap)

    @Test
    fun `solving the first board deals the next one`() {
        val vm = newViewModel(FakeMatchingPairsPuzzles(random = listOf(twoPairBoard("a"), twoPairBoard("b"))))

        vm.solveTwoPairBoard()

        val session = assertNotNull(vm.session)
        assertEquals("b", session.puzzleSession.puzzle.id)
        assertEquals(1, session.puzzlesSolved)
    }

    @Test
    fun `every board asks the bank for the smaller size of its tier`() {
        val puzzles = FakeMatchingPairsPuzzles(random = listOf(twoPairBoard("a"), twoPairBoard("b")))
        val vm = newViewModel(puzzles)

        vm.solveTwoPairBoard()

        assertEquals(listOf<Pair<Difficulty, Int?>>(Difficulty.EASY to 8, Difficulty.EASY to 8), puzzles.requests)
    }

    @Test
    fun `a board that was already served ends the run as bank exhausted`() {
        val vm = newViewModel(FakeMatchingPairsPuzzles(random = listOf(twoPairBoard("a"), twoPairBoard("a"))))
        val results = mutableListOf<ChallengerResult>()
        val collector = CoroutineScope(mainDispatcherRule.dispatcher).launch { vm.result.collect { results += it } }

        vm.solveTwoPairBoard()
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(1_000)
        collector.cancel()

        assertEquals("bank_exhausted", results.single().reason)
    }
}
