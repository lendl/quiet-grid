package com.quietgrid.app.core.yearreview

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class YearPagesTest {

    private val nothingEarned = YearPage.Earned(0, 0, 0, null)
    private val start = LocalDate(2026, 3, 2)

    private fun play(
        day: Int,
        game: GameId = GameId.SUDOKU,
        difficulty: Difficulty = Difficulty.MEDIUM,
        seconds: Int = 200,
        hour: Int = 12,
        solved: Boolean = true,
        daily: Boolean = false,
    ): YearPlay {
        val date = LocalDate.fromEpochDays(start.toEpochDays() + day)
        return YearPlay(game, difficulty, solved, seconds, LocalDateTime(date, LocalTime(hour, 0)), false, 0, date.toString().takeIf { daily })
    }

    private fun run(day: Int, puzzles: Int) = play(day, GameId.CHIMPTEST).copy(isChallenger = true, challengerSolved = puzzles)

    private fun candidates(plays: List<YearPlay>, earned: YearPage.Earned = nothingEarned) =
        yearPageCandidates(plays, playsByGame(plays), earned)

    private inline fun <reified P : YearPage> strengthOf(plays: List<YearPlay>, earned: YearPage.Earned = nothingEarned): Double? =
        candidates(plays, earned).firstOrNull { it.page is P }?.strength

    private inline fun <reified P : YearPage> pageOf(plays: List<YearPlay>): P =
        assertNotNull(candidates(plays).firstNotNullOfOrNull { it.page as? P })

    private fun earnedWith(strength: Double) = YearPageCandidate(nothingEarned, strength)
    private fun favorites(strength: Double) = YearPageCandidate(YearPage.FavoriteGames(emptyList()), strength)
    private fun dailies(strength: Double) = YearPageCandidate(YearPage.DailyPuzzles(20, emptyList()), strength)
    private fun toughest(strength: Double) = YearPageCandidate(YearPage.ToughestWin(GameId.SUDOKU, Difficulty.HARD, 4, 1), strength)
    private fun bestRun(strength: Double) = YearPageCandidate(YearPage.BestRun(GameId.CHIMPTEST, 9, 3), strength)
    private fun busiest(strength: Double) = YearPageCandidate(YearPage.BusiestDay(start, 9, 2), strength)

    @Test
    fun aPageUnderItsLimitIsNotPicked() {
        assertEquals(emptyList(), pickYearPages(listOf(toughest(0.99))))
    }

    @Test
    fun oneGroupGivesOnlyItsStrongestPage() {
        assertEquals(listOf(bestRun(2.0).page), pickYearPages(listOf(toughest(1.5), bestRun(2.0))))
    }

    @Test
    fun atMostThreePagesArePicked() {
        val picked = pickYearPages(listOf(favorites(1.0), toughest(1.5), busiest(1.5), earnedWith(1.5)))
        assertEquals(listOf(toughest(1.5).page, busiest(1.5).page, nothingEarned), picked)
    }

    @Test
    fun strengthIsCappedSoATieGoesToTheGroupOrder() {
        val picked = pickYearPages(listOf(dailies(9.0), toughest(3.0), busiest(3.0), earnedWith(3.0)))
        assertEquals(listOf(toughest(3.0).page, busiest(3.0).page, nothingEarned), picked)
    }

    @Test
    fun favoritesNeedTwoGames() {
        assertNull(strengthOf<YearPage.FavoriteGames>(List(12) { play(it) }))
        assertEquals(1.0, strengthOf<YearPage.FavoriteGames>(listOf(play(0), play(1, GameId.TAKUZU))))
    }

    @Test
    fun twentyDailiesReachTheLimit() {
        assertEquals(1.0, strengthOf<YearPage.DailyPuzzles>(List(20) { play(it, daily = true) }))
    }

    @Test
    fun theSameDailyPlayedTwiceCountsOnce() {
        val plays = listOf(play(0, daily = true), play(0, hour = 15, daily = true))
        assertEquals(1, pageOf<YearPage.DailyPuzzles>(plays).solved)
    }

    @Test
    fun aTwentyPercentGainReachesTheFasterLimit() {
        val plays = List(5) { play(it, seconds = 500) } + List(5) { play(it + 5, seconds = 400) }
        assertEquals(1.0, strengthOf<YearPage.GotFaster>(plays))
        assertEquals(YearPage.GotFaster(GameId.SUDOKU, Difficulty.MEDIUM, 500, 400), pageOf<YearPage.GotFaster>(plays))
    }

    @Test
    fun nineSolvesAreTooFewForFaster() {
        assertNull(strengthOf<YearPage.GotFaster>(List(5) { play(it, seconds = 500) } + List(4) { play(it + 5, seconds = 100) }))
    }

    @Test
    fun aGainOfAFewSecondsIsNotFaster() {
        assertNull(strengthOf<YearPage.GotFaster>(List(5) { play(it, seconds = 18) } + List(5) { play(it + 5, seconds = 9) }))
    }

    @Test
    fun fasterDoesNotMixDifficulties() {
        val plays = List(5) { play(it, difficulty = Difficulty.EXPERT, seconds = 900) } + List(5) { play(it + 5, difficulty = Difficulty.EASY, seconds = 100) }
        assertNull(strengthOf<YearPage.GotFaster>(plays))
    }

    @Test
    fun oneWinInTwoTriesReachesTheToughestLimit() {
        assertEquals(1.0, strengthOf<YearPage.ToughestWin>(List(4) { play(it, solved = it > 1) }))
    }

    @Test
    fun threeTriesAreTooFewForToughest() {
        assertNull(strengthOf<YearPage.ToughestWin>(List(3) { play(it, solved = it == 2) }))
    }

    @Test
    fun aGameNeverWonIsNotAToughestWin() {
        assertNull(strengthOf<YearPage.ToughestWin>(List(8) { play(it, solved = false) }))
    }

    @Test
    fun stubbornComparesWithTheNormalTimeOfTheSameLevel() {
        val plays = List(5) { play(it, seconds = 200) } + play(5, seconds = 500) + play(6, GameId.KILLERSUDOKU, seconds = 3000)
        assertEquals(1.0, strengthOf<YearPage.StubbornPuzzle>(plays))
        assertEquals(YearPage.StubbornPuzzle(GameId.SUDOKU, 500, 200, LocalDate(2026, 3, 7)), pageOf<YearPage.StubbornPuzzle>(plays))
    }

    @Test
    fun aSolveUnderFiveMinutesIsNotStubborn() {
        assertNull(strengthOf<YearPage.StubbornPuzzle>(List(5) { play(it, seconds = 20) } + play(5, seconds = 299)))
    }

    @Test
    fun theMomentIsTheDayAndPartWithMostSolves() {
        val plays = List(8) { play(it * 7, hour = 20) } + List(12) { play(it, hour = 8) }
        val page = pageOf<YearPage.FavoriteMoment>(plays)
        assertEquals(DayOfWeek.MONDAY, page.day)
        assertEquals(DayPart.EVENING, page.part)
        assertEquals(8, page.solvedThen)
    }

    @Test
    fun morningsOnEveryDayNameTheMorningAndNoDay() {
        val page = pageOf<YearPage.FavoriteMoment>(List(18) { play(it, hour = 8) } + List(4) { play(it, hour = 20) })
        assertNull(page.day)
        assertEquals(DayPart.MORNING, page.part)
        assertEquals(18, page.solvedThen)
    }

    @Test
    fun aDayWithASmallShareOfItsPartIsNotNamed() {
        val page = pageOf<YearPage.FavoriteMoment>(List(16) { play(it, hour = 8) } + List(4) { play(it * 7, hour = 8) })
        assertNull(page.day)
        assertEquals(20, page.solvedThen)
    }

    @Test
    fun nineteenSolvesAreTooFewForAMoment() {
        assertNull(strengthOf<YearPage.FavoriteMoment>(List(19) { play(it * 7) }))
    }

    @Test
    fun theMomentComesBeforeAVeryBusyDay() {
        val pages = pickYearPages(candidates(List(20) { play(it, hour = it % 24) } + List(30) { play(40) }))
        assertTrue(pages.any { it is YearPage.FavoriteMoment })
        assertTrue(pages.none { it is YearPage.BusiestDay })
    }

    @Test
    fun theMomentKeepsItsPlaceWhenEveryOtherGroupIsStrong() {
        val plays = List(60) { play(it, daily = true) } + List(8) { play(it, GameId.HASHI, solved = it == 0) }
        val pages = pickYearPages(candidates(plays, YearPage.Earned(60, 9, 20, "a")))
        assertEquals(listOf(YearPage.ToughestWin::class, YearPage.FavoriteMoment::class, YearPage.Earned::class), pages.map { it::class })
    }

    @Test
    fun theBusiestDayNeedsFivePuzzlesAndThreeTimesNormal() {
        val calm = (1..6).map { play(it) }
        assertEquals(1.0, strengthOf<YearPage.BusiestDay>(calm + List(5) { play(0) }))
        assertTrue(assertNotNull(strengthOf<YearPage.BusiestDay>(calm + List(4) { play(0) })) < 1.0)
    }

    @Test
    fun theBestRunNeedsThreeRuns() {
        assertNull(strengthOf<YearPage.BestRun>(listOf(run(0, 4), run(1, 9))))
        assertEquals(1.5, strengthOf<YearPage.BestRun>(listOf(run(0, 4), run(1, 4), run(2, 9))))
    }

    @Test
    fun earnedNeedsTwoKinds() {
        assertNull(strengthOf<YearPage.Earned>(emptyList(), YearPage.Earned(20, 0, 0, null)))
        assertEquals(1.0, strengthOf<YearPage.Earned>(emptyList(), YearPage.Earned(7, 0, 1, "a")))
    }

    @Test
    fun aDecemberPlayerWithFewPuzzlesGetsOnlyFavorites() {
        val plays = List(9) { play(it) } + List(5) { play(it, GameId.TAKUZU, hour = 20) }
        val pages = pickYearPages(candidates(plays, YearPage.Earned(3, 0, 1, "a")))
        assertEquals(listOf<YearPage>(YearPage.FavoriteGames(listOf(GamePlays(GameId.SUDOKU, 9), GamePlays(GameId.TAKUZU, 5)))), pages)
    }

    @Test
    fun aDailyPlayerGetsTheDailiesPageInsteadOfFavorites() {
        val plays = List(60) { play(it, daily = true) } + play(3, GameId.TAKUZU)
        val pages = pickYearPages(candidates(plays))
        assertTrue(pages.any { it is YearPage.DailyPuzzles })
        assertTrue(pages.none { it is YearPage.FavoriteGames })
    }
}
