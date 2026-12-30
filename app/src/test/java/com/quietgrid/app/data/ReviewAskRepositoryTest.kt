package com.quietgrid.app.data

import com.quietgrid.app.core.REVIEW_ASK_PLAY_SECONDS
import com.quietgrid.app.testutil.FakeHistoryStore
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReviewAskRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `the ask waits until four hours of play`() = runTest {
        val repository = ReviewAskRepository(newDataStore(backgroundScope), FakeHistoryStore())

        repository.addPlaySeconds(REVIEW_ASK_PLAY_SECONDS - 30)

        assertFalse(repository.claimAsk(beQuiet = false))
    }

    @Test
    fun `the ask is given once after four hours of play`() = runTest {
        val repository = ReviewAskRepository(newDataStore(backgroundScope), FakeHistoryStore())

        repository.addPlaySeconds(REVIEW_ASK_PLAY_SECONDS)

        assertTrue(repository.claimAsk(beQuiet = false))
        assertFalse(repository.claimAsk(beQuiet = false))
    }

    @Test
    fun `be quiet skips the ask without using it up`() = runTest {
        val repository = ReviewAskRepository(newDataStore(backgroundScope), FakeHistoryStore())
        repository.addPlaySeconds(REVIEW_ASK_PLAY_SECONDS)

        assertFalse(repository.claimAsk(beQuiet = true))
        assertTrue(repository.claimAsk(beQuiet = false))
    }

    @Test
    fun `time already in play history counts toward the ask`() = runTest {
        val history = FakeHistoryStore()
        history.appendRecord(record(elapsedSeconds = (REVIEW_ASK_PLAY_SECONDS - 10).toInt()))
        val repository = ReviewAskRepository(newDataStore(backgroundScope), history)

        repository.addPlaySeconds(30)

        assertTrue(repository.claimAsk(beQuiet = false))
    }

    @Test
    fun `play history is counted only once`() = runTest {
        val history = FakeHistoryStore()
        history.appendRecord(record(elapsedSeconds = (REVIEW_ASK_PLAY_SECONDS / 2).toInt()))
        val repository = ReviewAskRepository(newDataStore(backgroundScope), history)

        repository.addPlaySeconds(30)
        repository.addPlaySeconds(30)

        assertFalse(repository.claimAsk(beQuiet = false))
    }

    private fun record(elapsedSeconds: Int) = PlayRecord(
        gameId = "sudoku",
        difficulty = "easy",
        solved = true,
        score = 100,
        elapsedSeconds = elapsedSeconds,
        timestampMillis = 1_766_000_000_000L,
    )

    private fun newDataStore(scope: CoroutineScope) =
        preferencesDataStoreForTest(scope) { tempFolder.newFile("review_ask_test.preferences_pb") }
}
