package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.ActiveSessionEnvelope
import com.quietgrid.app.platform.BundledFiles
import com.quietgrid.app.platform.MotionSettings
import com.quietgrid.app.session.AppForeground
import com.quietgrid.app.testutil.FakeBadgeStore
import com.quietgrid.app.testutil.FakeHistoryStore
import com.quietgrid.app.testutil.FakeJourneyStore
import com.quietgrid.app.testutil.FakeSessionStore
import com.quietgrid.app.testutil.FakeStatsStore
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test

class CryptarithmViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val puzzles = FakeCryptarithmPuzzles(random = listOf(CRYPTARITHM_MEDIUM_ENTRY))

    private fun newViewModel(sessionStore: FakeSessionStore = FakeSessionStore(), resume: Boolean = false) =
        CryptarithmPlayViewModel(
            mockk<BundledFiles>(relaxed = true),
            sessionStore,
            FakeStatsStore(),
            FakeHistoryStore(),
            FakeJourneyStore(),
            FakeBadgeStore(),
            AppForeground { false },
            MotionSettings { false },
            Difficulty.MEDIUM,
            resume = resume,
            journey = null,
            puzzles = puzzles,
        ).also { it.hintDispatcher = mainDispatcherRule.dispatcher }

    private fun CryptarithmPlayViewModel.enter(letter: Char, digit: Int) {
        onLetter(letter)
        onDigit(digit)
    }

    private fun savedStore(persisted: CryptarithmPersistedSession) = FakeSessionStore().apply {
        preload(
            ActiveSessionEnvelope(
                gameId = GameId.CRYPTARITHM.key,
                elapsedSeconds = 30.0,
                payload = Json.encodeToString(CryptarithmPersistedSession.serializer(), persisted),
            ),
        )
    }

    private fun persisted(digits: Map<String, Int>, hintMemory: Map<String, List<Int>> = emptyMap()) =
        CryptarithmPersistedSession(
            entry = CRYPTARITHM_MEDIUM_ENTRY,
            digits = digits,
            notes = emptyMap(),
            undo = emptyList(),
            mistakes = 0,
            hintsUsed = 0,
            hintMemory = hintMemory,
            placedOrder = digits.keys.filter { it != "C" },
            status = CryptarithmStatus.PLAYING.name,
        )

    @Test
    fun `a false line counts a mistake when checking is on`() {
        val viewModel = newViewModel()

        viewModel.enter('D', 5)
        viewModel.enter('F', 7)

        assertEquals(1, viewModel.session?.mistakes)
    }

    @Test
    fun `a false line counts nothing when checking is off`() {
        val viewModel = newViewModel()
        viewModel.showMistakes = false

        viewModel.enter('D', 5)
        viewModel.enter('F', 7)

        assertEquals(0, viewModel.session?.mistakes)
    }

    @Test
    fun `another valid answer wins`() {
        val viewModel = newViewModel()
        val results = mutableListOf<CryptarithmResult>()
        val collectJob = CoroutineScope(mainDispatcherRule.dispatcher).launch { viewModel.result.collect { results.add(it) } }

        viewModel.enter('D', 5)
        viewModel.enter('F', 8)
        viewModel.enter('H', 4)
        viewModel.enter('K', 2)
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(1300)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        assertTrue(results.single().solved)
        collectJob.cancel()
    }

    @Test
    fun `a hint is counted`() {
        val viewModel = newViewModel()

        viewModel.onHint()

        assertEquals(1, viewModel.session?.hintsUsed)
    }

    @Test
    fun `undo does not count a mistake`() {
        val viewModel = newViewModel()
        viewModel.enter('D', 5)
        viewModel.enter('F', 7)
        viewModel.enter('D', 4)

        viewModel.onUndo()

        assertEquals(1, viewModel.session?.mistakes)
    }

    @Test
    fun `changing a digit clears hint memory`() {
        val viewModel = newViewModel(savedStore(persisted(mapOf("C" to 3), hintMemory = mapOf("D" to listOf(1)))), resume = true)

        viewModel.enter('D', 4)

        assertEquals(emptyMap(), viewModel.session?.hintMemory)
    }

    @Test
    fun `a restored session does not replay line feedback`() {
        val viewModel = newViewModel(savedStore(persisted(mapOf("C" to 3, "D" to 5, "F" to 7))), resume = true)

        assertNotNull(viewModel.session)
        assertEquals(emptyList(), viewModel.lineEvents)
    }

    @Test
    fun `a full wrong board shows the notice when checking is off`() {
        val viewModel = newViewModel()
        viewModel.showMistakes = false

        viewModel.enter('D', 5)
        viewModel.enter('F', 7)
        viewModel.enter('K', 2)
        viewModel.enter('H', 6)

        assertTrue(viewModel.notice)
    }
}
