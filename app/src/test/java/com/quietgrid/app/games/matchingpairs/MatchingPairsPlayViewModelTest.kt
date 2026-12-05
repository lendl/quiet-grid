package com.quietgrid.app.games.matchingpairs

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.session.FinishKind
import com.quietgrid.app.testutil.FakeBadgeStore
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.app.testutil.FakeJourneyStore
import com.quietgrid.app.testutil.FakeSessionStore
import com.quietgrid.app.testutil.FakeStatsStore
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Rule

@OptIn(ExperimentalCoroutinesApi::class)
class MatchingPairsPlayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sessionStore = FakeSessionStore()

    private fun newViewModel() = MatchingPairsPlayViewModel(
        mockk<BundledFiles>(relaxed = true),
        sessionStore,
        FakeStatsStore(),
        FakeHistoryStore(),
        FakeJourneyStore(),
        FakeBadgeStore(),
        AppForeground { false },
        MotionSettings { false },
        Difficulty.EASY,
        resume = false,
        journey = null,
        puzzles = FakeMatchingPairsPuzzles(random = listOf(twoPairBoard("a"))),
    )

    @Test
    fun `a mismatch turns both cards face down after one second`() {
        val vm = newViewModel()
        vm.onCardTap(0)
        vm.onCardTap(1)
        assertEquals(listOf(0, 1), assertNotNull(vm.session).play.open)

        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(MATCHINGPAIRS_MISMATCH_SHOW_MS + 1)

        assertEquals(emptyList(), assertNotNull(vm.session).play.open)
    }

    @Test
    fun `a match is saved`() {
        val vm = newViewModel()
        val savesBefore = sessionStore.saveCount
        vm.onCardTap(0)
        vm.onCardTap(3)

        val play = assertNotNull(vm.session).play
        assertTrue(play.matched[0] && play.matched[3])
        assertTrue(sessionStore.saveCount > savesBefore)
    }

    @Test
    fun `matching the last pair finishes the puzzle as a win`() {
        val vm = newViewModel()
        listOf(0, 3, 1, 2).forEach(vm::onCardTap)

        assertEquals(FinishKind.Win, vm.finishing.value)
    }
}
