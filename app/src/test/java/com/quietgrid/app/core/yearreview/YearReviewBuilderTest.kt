package com.quietgrid.app.core.yearreview

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.PlayRecord
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.Test

class YearReviewBuilderTest {

    private fun play(
        game: GameId,
        at: LocalDateTime,
        solved: Boolean = true,
        difficulty: Difficulty = Difficulty.EASY,
        seconds: Int = 300,
    ) = YearPlay(game, difficulty, solved, seconds, at)

    private fun sources(plays: List<YearPlay>, badges: Map<String, LocalDate> = emptyMap(), milestones: List<JourneyMilestoneFact> = emptyList()) =
        YearReviewSources(plays, badges, milestones)

    private fun dailyPlays(game: GameId, from: LocalDate, days: Int, hour: Int = 12): List<YearPlay> =
        (0 until days).map { play(game, LocalDateTime(LocalDate.fromEpochDays(from.toEpochDays() + it), LocalTime(hour, 0))) }

    @Test
    fun fewerThanTenPlaysGiveNoReview() {
        val plays = dailyPlays(GameId.SUDOKU, LocalDate(2026, 7, 1), 9)
        assertNull(buildYearReview(2026, sources(plays)))
    }

    @Test
    fun tenPlaysGiveAReview() {
        val plays = dailyPlays(GameId.SUDOKU, LocalDate(2026, 7, 1), 10)
        assertEquals(10, assertNotNull(buildYearReview(2026, sources(plays))).solved)
    }

    @Test
    fun betaGamesAreLeftOut() {
        val plays = dailyPlays(GameId.SUDOKU, LocalDate(2026, 7, 1), 4) + dailyPlays(GameId.NBACK, LocalDate(2026, 7, 1), 10)
        assertNull(buildYearReview(2026, sources(plays)))
    }

    @Test
    fun migratedRecordsAreUndatedPlaysOfTheFirstAppYearOnly() {
        val migrated = PlayRecord(gameId = GameId.SUDOKU.key, difficulty = "easy", solved = true, score = 0, elapsedSeconds = 0, timestampMillis = 1577836800000L)
        assertEquals(1, undatedPlays(listOf(migrated), 2026, TimeZone.UTC).size)
        assertEquals(0, undatedPlays(listOf(migrated), 2027, TimeZone.UTC).size)
    }

    @Test
    fun winRateCountsUnsolvedPuzzlesAndLeavesOutChallenger() {
        val solved = dailyPlays(GameId.SUDOKU, LocalDate(2026, 8, 1), 9)
        val lost = (1..3).map { play(GameId.TAKUZU, LocalDateTime(2026, 8, it, 13, 0), solved = false) }
        val challenger = play(GameId.TAKUZU, LocalDateTime(2026, 8, 4, 13, 0), solved = false).copy(isChallenger = true)
        assertEquals(75, assertNotNull(buildYearReview(2026, sources(solved + lost + challenger))).winRatePercent)
    }

    @Test
    fun timePlayedAddsUpEveryPlay() {
        val plays = dailyPlays(GameId.SUDOKU, LocalDate(2026, 8, 1), 15)
        val review = assertNotNull(buildYearReview(2026, sources(plays)))
        assertEquals(4500L, review.secondsPlayed)
    }

    @Test
    fun playsFromOtherYearsAreLeftOut() {
        val records = listOf(2025, 2026).flatMap { year ->
            (1..3).map { day ->
                val millis = LocalDateTime(year, 6, day, 12, 0).toInstant(TimeZone.UTC).toEpochMilliseconds()
                PlayRecord(gameId = GameId.SUDOKU.key, difficulty = "easy", solved = true, score = 0, elapsedSeconds = 60, timestampMillis = millis, lossReason = null)
            }
        }
        assertEquals(3, yearPlays(records, 2026, TimeZone.UTC).size)
    }

    @Test
    fun decemberReviewsThisYearAndJanuaryLastYear() {
        assertEquals(2026, reviewYearFor(LocalDate(2026, 12, 31)))
        assertEquals(2026, reviewYearFor(LocalDate(2027, 1, 15)))
        assertNull(reviewYearFor(LocalDate(2027, 2, 1)))
    }

    @Test
    fun undatedPlaysCountAsSolvedButNotAsDays() {
        val plays = dailyPlays(GameId.SUDOKU, LocalDate(2026, 9, 3), 10)
        val undated = dailyPlays(GameId.TAKUZU, LocalDate(2020, 1, 1), 10)
        val review = assertNotNull(buildYearReview(2026, sources(plays).copy(undatedRecords = undated)))
        assertEquals(20, review.solved)
        assertEquals(10, review.daysPlayed)
    }

    @Test
    fun undatedWinsDoNotRaiseTheWinRate() {
        val dated = dailyPlays(GameId.SUDOKU, LocalDate(2026, 9, 1), 5) +
            dailyPlays(GameId.SUDOKU, LocalDate(2026, 10, 1), 5).map { it.copy(solved = false) }
        val undated = dailyPlays(GameId.TAKUZU, LocalDate(2020, 1, 1), 10)
        val review = assertNotNull(buildYearReview(2026, sources(dated).copy(undatedRecords = undated)))
        assertEquals(50, review.winRatePercent)
    }

    @Test
    fun aYearWithoutASolvedPuzzleGivesNoReview() {
        val plays = dailyPlays(GameId.SUDOKU, LocalDate(2026, 7, 1), 12).map { it.copy(solved = false) }
        assertNull(buildYearReview(2026, sources(plays)))
    }

    @Test
    fun earnedCountsThisYearOnly() {
        val plays = dailyPlays(GameId.SUDOKU, LocalDate(2026, 8, 1), 10)
        val badges = mapOf("old" to LocalDate(2025, 5, 1), "first" to LocalDate(2026, 5, 1), "last" to LocalDate(2026, 6, 1))
        val milestones = listOf(
            JourneyMilestoneFact(GameId.TAKUZU, 1, LocalDate(2025, 9, 1)),
            JourneyMilestoneFact(GameId.TAKUZU, 2, LocalDate(2026, 9, 1)),
        )
        val review = assertNotNull(buildYearReview(2026, sources(plays, badges, milestones)))
        assertEquals(YearPage.Earned(streakDays = 10, chapters = 1, badges = 2, latestBadgeId = "last"), review.earned)
    }
}
