package com.quietgrid.app.ui.yearreview

import androidx.lifecycle.viewModelScope
import com.quietgrid.app.MainDispatcherRule
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.PlayRecord
import com.quietgrid.app.data.SettingsRepository
import com.quietgrid.app.data.preferencesDataStoreForTest
import com.quietgrid.app.testutil.FakeBadgeStore
import com.quietgrid.app.testutil.FakeHistoryStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class YearReviewViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private val viewModels = mutableListOf<YearReviewViewModel>()
    private val storeScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val settings by lazy {
        SettingsRepository(preferencesDataStoreForTest(storeScope) { folder.root.resolve("settings.preferences_pb") })
    }

    @After
    fun tearDown() = runBlocking {
        viewModels.forEach { it.viewModelScope.coroutineContext.job.cancelAndJoin() }
        storeScope.coroutineContext.job.cancelAndJoin()
    }

    private suspend fun viewModelOn(today: LocalDate): YearReviewViewModel {
        val history = FakeHistoryStore()
        (1..10).forEach { day ->
            val millis = LocalDateTime(2026, 9, day, 12, 0).toInstant(TimeZone.UTC).toEpochMilliseconds()
            history.appendRecord(PlayRecord(GameId.SUDOKU.key, "easy", solved = true, score = 0, elapsedSeconds = 60, timestampMillis = millis))
        }
        return YearReviewViewModel(history, FakeBadgeStore(), settings, { emptyList() }, { today }, TimeZone.UTC).also { viewModels += it }
    }

    private suspend fun YearReviewViewModel.loaded(): YearReviewUiState = state.first { !it.loading }

    @Test
    fun `January shows the card for last year`() = runBlocking {
        val state = viewModelOn(LocalDate(2027, 1, 10)).loaded()

        assertEquals(2026, assertNotNull(state.review).year)
        assertFalse(state.cardHidden)
    }

    @Test
    fun `February has no review`() = runBlocking {
        assertNull(viewModelOn(LocalDate(2027, 2, 1)).loaded().review)
    }

    @Test
    fun `hiding the card keeps the review`() = runBlocking {
        val viewModel = viewModelOn(LocalDate(2026, 12, 31))

        viewModel.hideCard()

        assertNotNull(viewModel.state.first { it.cardHidden }.review)
        Unit
    }

    @Test
    fun `Be quiet hides the card and keeps the review`() = runBlocking {
        settings.setBeQuiet(true)

        val state = viewModelOn(LocalDate(2026, 12, 31)).loaded()

        assertTrue(state.cardHidden)
        assertNotNull(state.review)
        Unit
    }
}
