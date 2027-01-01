package com.quietgrid.app.core.yearreview

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

enum class DayPart { MORNING, AFTERNOON, EVENING, NIGHT }

data class JourneyMilestoneFact(val gameId: GameId, val chapterNumber: Int?, val date: LocalDate)

data class YearReviewSources(
    val records: List<YearPlay>,
    val badgesEarned: Map<String, LocalDate> = emptyMap(),
    val journeyMilestones: List<JourneyMilestoneFact> = emptyList(),
    val undatedRecords: List<YearPlay> = emptyList(),
)

data class YearPlay(
    val gameId: GameId,
    val difficulty: Difficulty?,
    val solved: Boolean,
    val elapsedSeconds: Int,
    val endedAt: LocalDateTime,
    val isChallenger: Boolean = false,
    val challengerSolved: Int = 0,
    val dailyDate: String? = null,
)

data class GamePlays(val gameId: GameId, val plays: Int)

enum class YearPageGroup { SKILL, EARNED, WHEN, WHAT }

sealed interface YearPage {
    val group: YearPageGroup

    data class FavoriteGames(val games: List<GamePlays>) : YearPage {
        override val group get() = YearPageGroup.WHAT
    }

    data class DailyPuzzles(val solved: Int, val games: List<GamePlays>) : YearPage {
        override val group get() = YearPageGroup.WHAT
    }

    data class GotFaster(val gameId: GameId, val difficulty: Difficulty, val firstSeconds: Int, val lastSeconds: Int) : YearPage {
        override val group get() = YearPageGroup.SKILL
        val gainSeconds: Int get() = firstSeconds - lastSeconds
    }

    data class ToughestWin(val gameId: GameId, val difficulty: Difficulty, val plays: Int, val wins: Int) : YearPage {
        override val group get() = YearPageGroup.SKILL
    }

    data class StubbornPuzzle(val gameId: GameId, val seconds: Int, val normalSeconds: Int, val date: LocalDate) : YearPage {
        override val group get() = YearPageGroup.SKILL
    }

    data class FavoriteMoment(val day: DayOfWeek?, val part: DayPart, val solvedThen: Int, val solved: Int, val solvedBySlot: List<List<Int>>) : YearPage {
        override val group get() = YearPageGroup.WHEN
    }

    data class BusiestDay(val date: LocalDate, val solved: Int, val normalSolved: Int) : YearPage {
        override val group get() = YearPageGroup.WHEN
    }

    data class BestRun(val gameId: GameId, val puzzles: Int, val normalPuzzles: Int) : YearPage {
        override val group get() = YearPageGroup.SKILL
    }

    data class Earned(val streakDays: Int, val chapters: Int, val badges: Int, val latestBadgeId: String?) : YearPage {
        override val group get() = YearPageGroup.EARNED
    }
}

data class YearPageCandidate(val page: YearPage, val strength: Double)

data class YearReview(
    val year: Int,
    val solved: Int,
    val secondsPlayed: Long,
    val daysPlayed: Int,
    val winRatePercent: Int?,
    val topGames: List<GamePlays>,
    val earned: YearPage.Earned,
    val toughestWin: YearPage.ToughestWin?,
    val pages: List<YearPage>,
)
