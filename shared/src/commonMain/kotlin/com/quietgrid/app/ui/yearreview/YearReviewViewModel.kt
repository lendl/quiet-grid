package com.quietgrid.app.ui.yearreview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.core.today
import com.quietgrid.app.core.yearreview.JourneyMilestoneFact
import com.quietgrid.app.core.yearreview.YEAR_REVIEW_GAMES
import com.quietgrid.app.core.yearreview.YearReview
import com.quietgrid.app.core.yearreview.YearReviewSources
import com.quietgrid.app.core.yearreview.buildYearReview
import com.quietgrid.app.core.yearreview.reviewYearFor
import com.quietgrid.app.core.yearreview.undatedPlays
import com.quietgrid.app.core.yearreview.yearPlays
import com.quietgrid.app.data.BadgeStore
import com.quietgrid.app.data.JOURNEY_MILESTONE_CHAPTER
import com.quietgrid.app.data.JOURNEY_MILESTONE_JOURNEY
import com.quietgrid.app.data.JourneyMilestoneEntity
import com.quietgrid.app.data.PlayHistoryStore
import com.quietgrid.app.data.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

data class YearReviewUiState(
    val loading: Boolean = true,
    val review: YearReview? = null,
    val cardHidden: Boolean = false,
)

class YearReviewViewModel(
    history: PlayHistoryStore,
    badges: BadgeStore,
    private val settings: SettingsRepository,
    milestones: suspend () -> List<JourneyMilestoneEntity>,
    private val todayDate: () -> LocalDate = { today() },
    private val timeZone: TimeZone = TimeZone.currentSystemDefault(),
    computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private val year: Int? = reviewYearFor(todayDate())

    private val milestoneFacts: Flow<List<JourneyMilestoneFact>> = flow {
        emit(milestones().mapNotNull { it.toFact(timeZone) })
    }

    private val review: Flow<YearReview?> = if (year == null) {
        flowOf(null)
    } else {
        combine(history.allRecords(), badges.earned, milestoneFacts) { records, earned, journey ->
            buildYearReview(
                year,
                YearReviewSources(
                    records = yearPlays(records, year, timeZone),
                    badgesEarned = earned,
                    journeyMilestones = journey,
                    undatedRecords = undatedPlays(records, year, timeZone),
                ),
            )
        }.flowOn(computeDispatcher)
    }

    val state: StateFlow<YearReviewUiState> = combine(review, settings.settings) { review, prefs ->
        YearReviewUiState(loading = false, review = review, cardHidden = prefs.beQuiet || year?.toString() in prefs.yearReviewHiddenYears)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), YearReviewUiState())

    fun hideCard() {
        val hiddenYear = year ?: return
        viewModelScope.launch { settings.hideYearReviewCard(hiddenYear) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

private fun JourneyMilestoneEntity.toFact(timeZone: TimeZone): JourneyMilestoneFact? {
    val chapter = when (kind) {
        JOURNEY_MILESTONE_CHAPTER -> chapterIndex
        JOURNEY_MILESTONE_JOURNEY -> null
        else -> return null
    }
    val game = YEAR_REVIEW_GAMES.firstOrNull { scope == it.key || scope.startsWith(it.key + "_") } ?: return null
    val date = Instant.fromEpochMilliseconds(achievedMillis).toLocalDateTime(timeZone).date
    return JourneyMilestoneFact(game, chapter, date)
}
