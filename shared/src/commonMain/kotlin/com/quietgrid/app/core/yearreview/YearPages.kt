package com.quietgrid.app.core.yearreview

import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.math.min

const val PICKED_PAGES_MAX = 3

private const val STRENGTH_MIN = 1.0
private const val STRENGTH_MAX = 3.0
private const val FAVORITES_STRENGTH = 1.0
private const val FAVORITES_MIN_GAMES = 2
private const val FAVORITES_SHOWN = 4
private const val DAILIES_LIMIT = 20
private const val DAILY_GAMES_SHOWN = 3
private const val FASTER_MIN_SOLVES = 10
private const val FASTER_WINDOW = 5
private const val FASTER_LIMIT_PERCENT = 20
private const val FASTER_MIN_GAIN_SECONDS = 10
private const val TOUGHEST_MIN_PLAYS = 4
private const val TOUGHEST_LIMIT_PLAYS_PER_WIN = 2.0
private const val STUBBORN_MIN_SOLVES = 5
private const val STUBBORN_MIN_SECONDS = 300
private const val STUBBORN_LIMIT_TIMES_NORMAL = 2.5
private const val MOMENT_MIN_SOLVES = 20
private const val MOMENT_DAY_MIN_PERCENT = 15
private const val MOMENT_DAY_MIN_PERCENT_OF_PART = 40
private const val BUSIEST_LIMIT_SOLVED = 5
private const val BUSIEST_LIMIT_TIMES_NORMAL = 3
private const val RUN_MIN_RUNS = 3
private const val RUN_MIN_PUZZLES = 5
private const val RUN_LIMIT_TIMES_NORMAL = 1.5
private const val EARNED_MIN_KINDS = 2
private const val STREAK_LIMIT_DAYS = 7
private const val CHAPTERS_LIMIT = 2
private const val BADGES_LIMIT = 5

private val PAGE_ORDER = listOf(
    YearPage.FavoriteGames::class,
    YearPage.DailyPuzzles::class,
    YearPage.GotFaster::class,
    YearPage.ToughestWin::class,
    YearPage.StubbornPuzzle::class,
    YearPage.FavoriteMoment::class,
    YearPage.BusiestDay::class,
    YearPage.BestRun::class,
    YearPage.Earned::class,
)

fun pickYearPages(candidates: List<YearPageCandidate>): List<YearPage> =
    candidates
        .filter { it.strength >= STRENGTH_MIN }
        .map { it.copy(strength = min(it.strength, STRENGTH_MAX)) }
        .groupBy { it.page.group }
        .values
        .map { group -> group.maxBy { it.strength } }
        .sortedWith(compareByDescending<YearPageCandidate> { it.strength }.thenBy { it.page.group.ordinal })
        .take(PICKED_PAGES_MAX)
        .map { it.page }
        .sortedBy { PAGE_ORDER.indexOf(it::class) }

fun yearPageCandidates(plays: List<YearPlay>, gamePlays: List<GamePlays>, earned: YearPage.Earned): List<YearPageCandidate> {
    val single = plays.filterNot { it.isChallenger }
    val solved = single.filter { it.solved }
    return listOfNotNull(
        favoriteGames(gamePlays),
        dailyPuzzles(solved),
        gotFaster(solved),
        toughestWin(single),
        stubbornPuzzle(solved),
        favoriteMoment(solved),
        busiestDay(solved),
        bestRun(plays),
        earnedCandidate(earned),
    )
}

fun playsByGame(plays: List<YearPlay>): List<GamePlays> =
    plays.groupingBy { it.gameId }.eachCount()
        .map { GamePlays(it.key, it.value) }
        .sortedWith(compareByDescending<GamePlays> { it.plays }.thenBy { it.gameId.ordinal })

private fun favoriteGames(games: List<GamePlays>): YearPageCandidate? {
    if (games.size < FAVORITES_MIN_GAMES) return null
    return YearPageCandidate(YearPage.FavoriteGames(games.take(FAVORITES_SHOWN)), FAVORITES_STRENGTH)
}

private fun dailyPuzzles(solved: List<YearPlay>): YearPageCandidate? {
    val dailies = solved.filter { it.dailyDate != null }.distinctBy { it.gameId to it.dailyDate }
    if (dailies.isEmpty()) return null
    return YearPageCandidate(
        YearPage.DailyPuzzles(dailies.size, playsByGame(dailies).take(DAILY_GAMES_SHOWN)),
        dailies.size.toDouble() / DAILIES_LIMIT,
    )
}

private fun gotFaster(solved: List<YearPlay>): YearPageCandidate? =
    solved.timedByLevel(FASTER_MIN_SOLVES).mapNotNull { (level, solves) ->
        val times = solves.sortedBy { it.endedAt }.map { it.elapsedSeconds }
        val first = times.take(FASTER_WINDOW).average()
        val last = times.takeLast(FASTER_WINDOW).average()
        if (first - last < FASTER_MIN_GAIN_SECONDS) return@mapNotNull null
        val percent = (first - last) * 100 / first
        YearPageCandidate(YearPage.GotFaster(level.gameId, level.difficulty, first.toInt(), last.toInt()), percent / FASTER_LIMIT_PERCENT)
    }.strongest()

private fun toughestWin(single: List<YearPlay>): YearPageCandidate? =
    single.byLevel().mapNotNull { (level, plays) ->
        val wins = plays.count { it.solved }
        if (plays.size < TOUGHEST_MIN_PLAYS || wins == 0) return@mapNotNull null
        YearPageCandidate(
            YearPage.ToughestWin(level.gameId, level.difficulty, plays.size, wins),
            plays.size.toDouble() / wins / TOUGHEST_LIMIT_PLAYS_PER_WIN,
        )
    }.strongest()

private fun stubbornPuzzle(solved: List<YearPlay>): YearPageCandidate? =
    solved.timedByLevel(STUBBORN_MIN_SOLVES).mapNotNull { (level, solves) ->
        val longest = solves.maxBy { it.elapsedSeconds }
        val normal = solves.map { it.elapsedSeconds }.median()
        if (longest.elapsedSeconds < STUBBORN_MIN_SECONDS) return@mapNotNull null
        YearPageCandidate(
            YearPage.StubbornPuzzle(level.gameId, longest.elapsedSeconds, normal, longest.endedAt.date),
            longest.elapsedSeconds.toDouble() / normal / STUBBORN_LIMIT_TIMES_NORMAL,
        )
    }.strongest()

private fun favoriteMoment(solved: List<YearPlay>): YearPageCandidate? {
    if (solved.size < MOMENT_MIN_SOLVES) return null
    val slots = DayPart.entries.map { part ->
        DayOfWeek.entries.map { day -> solved.count { it.endedAt.dayOfWeek == day && dayPartOf(it.endedAt.hour) == part } }
    }
    val top = slots.maxOf { it.max() }
    val topPart = slots.indexOfFirst { top in it }
    val dayStandsOut = top * 100 >= solved.size * MOMENT_DAY_MIN_PERCENT && top * 100 >= slots[topPart].sum() * MOMENT_DAY_MIN_PERCENT_OF_PART
    val page = if (dayStandsOut) {
        YearPage.FavoriteMoment(DayOfWeek.entries[slots[topPart].indexOf(top)], DayPart.entries[topPart], top, solved.size, slots)
    } else {
        val part = DayPart.entries.maxBy { slots[it.ordinal].sum() }
        YearPage.FavoriteMoment(null, part, slots[part.ordinal].sum(), solved.size, slots)
    }
    return YearPageCandidate(page, STRENGTH_MAX)
}

private fun busiestDay(solved: List<YearPlay>): YearPageCandidate? {
    val byDay: Map<LocalDate, Int> = solved.groupingBy { it.endedAt.date }.eachCount()
    val busiest = byDay.maxByOrNull { it.value } ?: return null
    val normal = byDay.values.toList().median()
    return YearPageCandidate(
        YearPage.BusiestDay(busiest.key, busiest.value, normal),
        min(busiest.value.toDouble() / BUSIEST_LIMIT_SOLVED, busiest.value.toDouble() / normal / BUSIEST_LIMIT_TIMES_NORMAL),
    )
}

private fun bestRun(plays: List<YearPlay>): YearPageCandidate? =
    plays.filter { it.isChallenger }.groupBy { it.gameId }.filterValues { it.size >= RUN_MIN_RUNS }.mapNotNull { (game, runs) ->
        val best = runs.maxOf { it.challengerSolved }
        val normal = runs.map { it.challengerSolved }.median().coerceAtLeast(1)
        if (best < RUN_MIN_PUZZLES) return@mapNotNull null
        YearPageCandidate(YearPage.BestRun(game, best, normal), best.toDouble() / normal / RUN_LIMIT_TIMES_NORMAL)
    }.strongest()

private fun earnedCandidate(earned: YearPage.Earned): YearPageCandidate? {
    if (listOf(earned.streakDays > 1, earned.chapters > 0, earned.badges > 0).count { it } < EARNED_MIN_KINDS) return null
    val strength = maxOf(
        earned.streakDays.toDouble() / STREAK_LIMIT_DAYS,
        earned.chapters.toDouble() / CHAPTERS_LIMIT,
        earned.badges.toDouble() / BADGES_LIMIT,
    )
    return YearPageCandidate(earned, strength)
}

private data class Level(val gameId: GameId, val difficulty: Difficulty)

private fun List<YearPlay>.byLevel(): Map<Level, List<YearPlay>> =
    mapNotNull { play -> play.difficulty?.let { Level(play.gameId, it) to play } }.groupBy({ it.first }, { it.second })

private fun List<YearPlay>.timedByLevel(minSolves: Int): Map<Level, List<YearPlay>> =
    filter { it.elapsedSeconds > 0 }.byLevel().filterValues { it.size >= minSolves }

private fun List<YearPageCandidate>.strongest(): YearPageCandidate? = maxByOrNull { it.strength }

private fun List<Int>.median(): Int = sorted()[(size - 1) / 2]

private fun dayPartOf(hour: Int): DayPart = when (hour) {
    in 5..11 -> DayPart.MORNING
    in 12..16 -> DayPart.AFTERNOON
    in 17..21 -> DayPart.EVENING
    else -> DayPart.NIGHT
}
