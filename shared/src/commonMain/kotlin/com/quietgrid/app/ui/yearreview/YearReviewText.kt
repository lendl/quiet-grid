package com.quietgrid.app.ui.yearreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.badges.BadgeCatalog
import com.quietgrid.app.games.gameDifficultyLabelRes
import com.quietgrid.app.platform.configurationLocaleTag
import com.quietgrid.app.platform.formatCount
import com.quietgrid.app.platform.formatDatePattern
import com.quietgrid.app.ui.components.badgeText
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.year_review_duration_hour
import com.quietgrid.shared.resources.year_review_duration_hour_min
import com.quietgrid.shared.resources.year_review_duration_min
import com.quietgrid.shared.resources.year_review_duration_min_sec
import com.quietgrid.shared.resources.year_review_duration_sec
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import org.jetbrains.compose.resources.stringResource

private const val WHOLE_HOURS_FROM = 100
private const val REFERENCE_YEAR = 2026
private const val REFERENCE_MONDAY = 5

@Composable
fun countText(n: Int): String {
    val locale = configurationLocaleTag()
    return remember(n, locale) { formatCount(n, locale) }
}

@Composable
fun gameName(gameId: GameId): String = stringResource(GameCatalog.get(gameId).titleRes)

@Composable
fun difficultyName(gameId: GameId, difficulty: Difficulty): String = stringResource(gameDifficultyLabelRes(gameId, difficulty))

@Composable
fun badgeName(badgeId: String): String? {
    val def = BadgeCatalog.byId(badgeId) ?: return null
    return stringResource(badgeText(def).nameRes)
}

@Composable
fun weekdayName(day: DayOfWeek, short: Boolean = false): String {
    val locale = configurationLocaleTag()
    return remember(day, short, locale) {
        formatDatePattern(LocalDate(REFERENCE_YEAR, Month.JANUARY, REFERENCE_MONDAY + day.ordinal), if (short) "EEE" else "EEEE", locale)
    }
}

private fun dayMonthPattern(languageTag: String): String = when (languageTag.substringBefore('-')) {
    "de" -> "d. MMMM"
    "es", "pt" -> "d 'de' MMMM"
    else -> "d MMMM"
}

@Composable
fun dayMonthText(date: LocalDate): String {
    val locale = configurationLocaleTag()
    return remember(date, locale) { formatDatePattern(date, dayMonthPattern(locale), locale) }
}

@Composable
fun durationText(seconds: Int): String {
    val minutes = seconds / 60
    val rest = seconds % 60
    return when {
        minutes == 0 -> stringResource(Res.string.year_review_duration_sec, rest)
        rest == 0 -> stringResource(Res.string.year_review_duration_min, minutes)
        else -> stringResource(Res.string.year_review_duration_min_sec, minutes, rest)
    }
}

@Composable
fun playTimeText(seconds: Long): String {
    val minutes = (seconds / 60).toInt()
    val hours = minutes / 60
    return when {
        hours == 0 -> stringResource(Res.string.year_review_duration_min, minutes)
        hours >= WHOLE_HOURS_FROM || minutes % 60 == 0 -> stringResource(Res.string.year_review_duration_hour, countText(hours))
        else -> stringResource(Res.string.year_review_duration_hour_min, hours, minutes % 60)
    }
}
