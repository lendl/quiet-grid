package com.quietgrid.app.core.yearreview

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.PlayRecord
import com.quietgrid.app.data.isLegacyMigratedTimestamp
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt
import kotlin.time.Instant

const val REVIEW_MIN_PLAYS = 10

private const val TOP_GAMES = 3
private const val FIRST_APP_YEAR = 2026

val YEAR_REVIEW_GAMES: Set<GameId> = GameCatalog.games.filterNot { it.beta }.map { it.id }.toSet()

fun reviewYearFor(today: LocalDate): Int? = when (today.month) {
    Month.DECEMBER -> today.year
    Month.JANUARY -> today.year - 1
    else -> null
}

fun yearPlays(records: List<PlayRecord>, year: Int, timeZone: TimeZone, games: Set<GameId> = YEAR_REVIEW_GAMES): List<YearPlay> =
    records.mapNotNull { it.toYearPlay(timeZone, games) }.filter { it.endedAt.year == year }.sortedBy { it.endedAt }

fun undatedPlays(records: List<PlayRecord>, year: Int, timeZone: TimeZone, games: Set<GameId> = YEAR_REVIEW_GAMES): List<YearPlay> =
    if (year != FIRST_APP_YEAR) emptyList() else records.filter { isLegacyMigratedTimestamp(it.timestampMillis) }.mapNotNull { it.toYearPlay(timeZone, games) }

private fun PlayRecord.toYearPlay(timeZone: TimeZone, games: Set<GameId>): YearPlay? {
    val game = games.firstOrNull { it.key == gameId } ?: return null
    return YearPlay(
        gameId = game,
        difficulty = Difficulty.entries.firstOrNull { it.key == difficulty },
        solved = solved,
        elapsedSeconds = elapsedSeconds,
        endedAt = Instant.fromEpochMilliseconds(timestampMillis).toLocalDateTime(timeZone),
        isChallenger = isChallenger,
        challengerSolved = puzzlesSolved ?: 0,
        dailyDate = dailyDate,
    )
}

fun buildYearReview(year: Int, sources: YearReviewSources): YearReview? {
    val plays = sources.records.filter { it.endedAt.year == year && it.gameId in YEAR_REVIEW_GAMES }
    if (plays.size < REVIEW_MIN_PLAYS) return null
    val counted = sources.undatedRecords.filter { it.gameId in YEAR_REVIEW_GAMES } + plays
    val solved = counted.sumOf { if (it.isChallenger) it.challengerSolved else if (it.solved) 1 else 0 }
    if (solved == 0) return null
    val playedDays = plays.map { it.endedAt.date }.toSet()
    val earned = earnedOf(sources, year, playedDays)
    val candidates = yearPageCandidates(plays, playsByGame(counted), earned)
    return YearReview(
        year = year,
        solved = solved,
        secondsPlayed = plays.sumOf { it.elapsedSeconds.toLong() },
        daysPlayed = playedDays.size,
        winRatePercent = winRatePercent(plays),
        topGames = playsByGame(counted).take(TOP_GAMES),
        earned = earned,
        toughestWin = candidates.firstOrNull { it.strength >= 1.0 && it.page is YearPage.ToughestWin }?.page as? YearPage.ToughestWin,
        pages = pickYearPages(candidates),
    )
}

private fun winRatePercent(plays: List<YearPlay>): Int? {
    val single = plays.filterNot { it.isChallenger }
    if (single.isEmpty()) return null
    return (single.count { it.solved } * 100.0 / single.size).roundToInt()
}

private fun earnedOf(sources: YearReviewSources, year: Int, playedDays: Set<LocalDate>): YearPage.Earned {
    val badges = sources.badgesEarned.filterValues { it.year == year }
    return YearPage.Earned(
        streakDays = longestStreak(playedDays),
        chapters = sources.journeyMilestones.count { it.date.year == year && it.chapterNumber != null && it.gameId in YEAR_REVIEW_GAMES },
        badges = badges.size,
        latestBadgeId = badges.maxByOrNull { it.value }?.key,
    )
}

private fun longestStreak(days: Set<LocalDate>): Int =
    days.filter { it.minus(1, DateTimeUnit.DAY) !in days }.maxOfOrNull { start ->
        generateSequence(start) { it.plus(1, DateTimeUnit.DAY) }.takeWhile { it in days }.count()
    } ?: 0
