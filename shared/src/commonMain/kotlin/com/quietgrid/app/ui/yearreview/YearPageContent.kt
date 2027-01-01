package com.quietgrid.app.ui.yearreview

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.yearreview.DayPart
import com.quietgrid.app.core.yearreview.GamePlays
import com.quietgrid.app.core.yearreview.YearPage
import com.quietgrid.app.core.yearreview.YearReview
import com.quietgrid.app.ui.components.GameIcon
import com.quietgrid.app.ui.theme.LocalIsPencilTheme
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.year_review_busiest_body
import com.quietgrid.shared.resources.year_review_busiest_title
import com.quietgrid.shared.resources.year_review_busiest_value
import com.quietgrid.shared.resources.year_review_card_brand
import com.quietgrid.shared.resources.year_review_cover_body
import com.quietgrid.shared.resources.year_review_dailies_body
import com.quietgrid.shared.resources.year_review_dailies_title
import com.quietgrid.shared.resources.year_review_dailies_value
import com.quietgrid.shared.resources.year_review_days
import com.quietgrid.shared.resources.year_review_days_label
import com.quietgrid.shared.resources.year_review_earned_badges
import com.quietgrid.shared.resources.year_review_earned_chapters
import com.quietgrid.shared.resources.year_review_earned_chapters_body
import com.quietgrid.shared.resources.year_review_earned_latest
import com.quietgrid.shared.resources.year_review_earned_streak
import com.quietgrid.shared.resources.year_review_earned_streak_body
import com.quietgrid.shared.resources.year_review_earned_title
import com.quietgrid.shared.resources.year_review_faster_body
import com.quietgrid.shared.resources.year_review_faster_title
import com.quietgrid.shared.resources.year_review_faster_value
import com.quietgrid.shared.resources.year_review_favorites_title
import com.quietgrid.shared.resources.year_review_moment_afternoon
import com.quietgrid.shared.resources.year_review_moment_body
import com.quietgrid.shared.resources.year_review_moment_evening
import com.quietgrid.shared.resources.year_review_moment_morning
import com.quietgrid.shared.resources.year_review_moment_night
import com.quietgrid.shared.resources.year_review_moment_title
import com.quietgrid.shared.resources.year_review_most_afternoon
import com.quietgrid.shared.resources.year_review_most_evening
import com.quietgrid.shared.resources.year_review_most_morning
import com.quietgrid.shared.resources.year_review_most_night
import com.quietgrid.shared.resources.year_review_open
import com.quietgrid.shared.resources.year_review_part_afternoon
import com.quietgrid.shared.resources.year_review_part_evening
import com.quietgrid.shared.resources.year_review_part_morning
import com.quietgrid.shared.resources.year_review_part_night
import com.quietgrid.shared.resources.year_review_run_body
import com.quietgrid.shared.resources.year_review_run_title
import com.quietgrid.shared.resources.year_review_run_value
import com.quietgrid.shared.resources.year_review_solved_label
import com.quietgrid.shared.resources.year_review_solved_title
import com.quietgrid.shared.resources.year_review_stubborn_body
import com.quietgrid.shared.resources.year_review_stubborn_title
import com.quietgrid.shared.resources.year_review_time_label
import com.quietgrid.shared.resources.year_review_times
import com.quietgrid.shared.resources.year_review_title
import com.quietgrid.shared.resources.year_review_toughest_body
import com.quietgrid.shared.resources.year_review_toughest_stamp
import com.quietgrid.shared.resources.year_review_toughest_title
import com.quietgrid.shared.resources.year_review_toughest_value
import com.quietgrid.shared.resources.year_review_win_rate_label
import kotlinx.datetime.DayOfWeek
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private const val WIN_CELLS = 25
private const val COVER_TITLE_SHARE = 0.135f
private val STAMP_RED = Color(0xFFE5372C)
private val COVER_BUTTON = Color(0xFFFFB84D)
private val COVER_BUTTON_INK = Color(0xFF2A1468)

@Composable
fun CoverPage(year: Int, paper: BookPaper, reveal: Reveal, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            CoverBlocks(reveal, Modifier.align(Alignment.BottomEnd).fillMaxHeight(0.8f))
            CoverText(year, paper, 34.sp, onOpen, Modifier.fillMaxWidth(0.5f).padding(start = 26.dp, end = 20.dp, top = 20.dp))
        } else {
            val titleSize = with(LocalDensity.current) { minOf(48.sp.toPx(), maxWidth.toPx() * COVER_TITLE_SHARE).toSp() }
            val top = if (maxHeight < SHORT_PAGE_HEIGHT) 20.dp else 44.dp
            Column(Modifier.fillMaxSize()) {
                CoverText(year, paper, titleSize, onOpen, Modifier.fillMaxWidth().padding(start = 26.dp, end = 20.dp, top = top))
                Box(Modifier.weight(1f).fillMaxWidth().padding(top = 16.dp), contentAlignment = Alignment.BottomCenter) {
                    CoverBlocks(reveal, Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true))
                }
            }
        }
    }
}

@Composable
private fun CoverText(year: Int, paper: BookPaper, titleSize: TextUnit, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val pencil = LocalIsPencilTheme.current
    Column(modifier) {
        BookText(stringResource(Res.string.year_review_card_brand), 16.sp, paper, weight = FontWeight.Bold)
        PageTitle(stringResource(Res.string.year_review_title, year), paper, titleSize, Modifier.padding(top = 10.dp))
        BookText(stringResource(Res.string.year_review_cover_body), 18.sp, paper, Modifier.padding(top = 14.dp), weight = FontWeight.Medium, soft = true)
        Button(
            onClick = onOpen,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (pencil) Color.White else COVER_BUTTON,
                contentColor = if (pencil) Color.Black else COVER_BUTTON_INK,
            ),
            modifier = Modifier.padding(top = 20.dp).heightIn(min = 52.dp),
        ) { Text(stringResource(Res.string.year_review_open), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}

@Composable
fun SolvedPage(review: YearReview, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    PuzzlePage(
        number,
        gameName(GameId.NONOGRAM),
        stringResource(Res.string.year_review_solved_title),
        paper,
        modifier,
        board = { NonogramNumberBoard(review.solved, reveal, it.clearAndSetSemantics { }) },
    ) {
        Column(Modifier.late(reveal), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BookText(countText(review.solved), 46.sp, paper.copy(ink = MaterialTheme.colorScheme.primary), Modifier.alignByBaseline())
                BookText(pluralStringResource(Res.plurals.year_review_solved_label, review.solved), 23.sp, paper, Modifier.alignByBaseline())
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (review.secondsPlayed >= SHOWN_TIME_MIN_SECONDS) {
                    StatTile(Icons.Filled.Schedule, playTimeText(review.secondsPlayed), stringResource(Res.string.year_review_time_label), paper, Modifier.weight(1f).fillMaxHeight())
                }
                StatTile(
                    Icons.Filled.CalendarToday,
                    pluralStringResource(Res.plurals.year_review_days, review.daysPlayed, review.daysPlayed),
                    stringResource(Res.string.year_review_days_label),
                    paper,
                    Modifier.weight(1f).fillMaxHeight(),
                )
            }
            review.winRatePercent?.let { WinRateTile(it, paper, reveal) }
        }
    }
}

@Composable
private fun StatTile(icon: ImageVector, value: String, label: String, paper: BookPaper, modifier: Modifier = Modifier) {
    Column(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BookText(value, 18.sp, paper, Modifier.weight(1f))
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        BookText(label, 15.sp, paper, Modifier.padding(top = 2.dp), weight = FontWeight.SemiBold, soft = true)
    }
}

@Composable
private fun WinRateTile(percent: Int, paper: BookPaper, reveal: Reveal) {
    val filled = MaterialTheme.colorScheme.primary
    val empty = MaterialTheme.colorScheme.surface
    val cells = (percent * WIN_CELLS / 100f).roundToInt()
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(20.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = filled, modifier = Modifier.size(28.dp))
            BookText("$percent%", 24.sp, paper)
            BookText(stringResource(Res.string.year_review_win_rate_label), 15.sp, paper, Modifier.weight(1f), weight = FontWeight.SemiBold, soft = true)
        }
        Canvas(Modifier.padding(top = 12.dp).fillMaxWidth().height(20.dp)) {
            val gap = 1.dp.toPx()
            val width = (size.width - gap * (WIN_CELLS - 1)) / WIN_CELLS
            repeat(WIN_CELLS) { i ->
                val shown = if (i < cells) reveal.at(1.7f + i * 0.035f, 0.3f) else 0f
                val x = i * (width + gap)
                drawRoundRect(empty, Offset(x, 0f), Size(width, size.height), CornerRadius(2.dp.toPx()))
                if (shown > 0f) {
                    drawRoundRect(
                        filled,
                        Offset(x + width * (1 - shown) / 2, size.height * (1 - shown) / 2),
                        Size(width * shown, size.height * shown),
                        CornerRadius(2.dp.toPx()),
                    )
                }
            }
        }
    }
}

@Composable
fun PickedPage(page: YearPage, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    when (page) {
        is YearPage.FavoriteGames -> FavoritesPage(page, number, paper, reveal, modifier)
        is YearPage.DailyPuzzles -> DailiesPage(page, number, paper, reveal, modifier)
        is YearPage.GotFaster -> FasterPage(page, number, paper, reveal, modifier)
        is YearPage.ToughestWin -> ToughestPage(page, number, paper, reveal, modifier)
        is YearPage.StubbornPuzzle -> StubbornPage(page, number, paper, reveal, modifier)
        is YearPage.FavoriteMoment -> MomentPage(page, number, paper, reveal, modifier)
        is YearPage.BusiestDay -> BusiestPage(page, number, paper, reveal, modifier)
        is YearPage.BestRun -> RunPage(page, number, paper, reveal, modifier)
        is YearPage.Earned -> EarnedPage(page, number, paper, reveal, modifier)
    }
}

@Composable
private fun FavoritesPage(page: YearPage.FavoriteGames, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    val names = page.games.map { gameName(it.gameId) }
    PuzzlePage(
        number,
        gameName(GameId.WORDSEARCH),
        stringResource(Res.string.year_review_favorites_title),
        paper,
        modifier,
        board = { WordSearchBoard(names, reveal, it.clearAndSetSemantics { }) },
    ) {
        Column(Modifier.late(reveal), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            page.games.forEachIndexed { i, game ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    GameIcon(game.gameId, size = 46.dp)
                    BookText(names[i], 20.sp, paper, Modifier.weight(1f))
                    BookText(pluralStringResource(Res.plurals.year_review_times, game.plays, game.plays), 18.sp, paper, weight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DailiesPage(page: YearPage.DailyPuzzles, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    val top = page.games.first()
    PuzzlePage(
        number,
        gameName(GameId.MATCHINGPAIRS),
        stringResource(Res.string.year_review_dailies_title),
        paper,
        modifier,
        board = { PairsBoard(page.games, reveal, it.clearAndSetSemantics { }) },
    ) {
        PageResult(
            stringResource(Res.string.year_review_dailies_value, page.solved),
            stringResource(Res.string.year_review_dailies_body, gameName(top.gameId), top.plays, page.solved),
            paper,
            reveal,
        )
    }
}

@Composable
private fun PairsBoard(games: List<GamePlays>, reveal: Reveal, modifier: Modifier = Modifier) {
    val cards = when (games.size) {
        1 -> listOf(listOf(0, 0))
        2 -> listOf(listOf(0, 1), listOf(1, 0))
        else -> listOf(listOf(1, 0, 2), listOf(2, 1, 0))
    }
    val face = when {
        LocalIsPencilTheme.current -> MaterialTheme.colorScheme.outlineVariant
        isBookDark() -> Color(0xFFEEEAF4)
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val back = MaterialTheme.colorScheme.secondaryContainer
    val mark = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.35f)
    val cols = cards.first().size
    BoxWithConstraints(modifier.aspectRatio(cols.toFloat() / cards.size)) {
        val card = (maxWidth - 6.dp * (cols - 1)) / cols
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            cards.forEachIndexed { r, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { pair ->
                        val shape = RoundedCornerShape(card * 0.14f)
                        Box(Modifier.size(card), contentAlignment = Alignment.Center) {
                            val turned = { reveal.at(0.3f + pair * 0.55f + r * 0.2f, 0.3f) }
                            Box(
                                Modifier.fillMaxSize().graphicsLayer {
                                    scaleX = ((turned() - 0.5f) * 2).coerceIn(0f, 1f)
                                }.background(face, shape),
                                contentAlignment = Alignment.Center,
                            ) { GameIcon(games[pair].gameId, size = card * 0.72f) }
                            Box(
                                Modifier.fillMaxSize().graphicsLayer {
                                    scaleX = (1f - turned() * 2).coerceIn(0f, 1f)
                                }.background(back, shape),
                                contentAlignment = Alignment.Center,
                            ) { Box(Modifier.size(card * 0.17f).graphicsLayer { rotationZ = 45f }.background(mark)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FasterPage(page: YearPage.GotFaster, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    PuzzlePage(
        number,
        gameName(GameId.SUDOKU),
        stringResource(Res.string.year_review_faster_title),
        paper,
        modifier,
        board = { SudokuBoard(reveal, it.clearAndSetSemantics { }) },
    ) {
        PageResult(
            stringResource(Res.string.year_review_faster_value, durationText(page.gainSeconds)),
            stringResource(
                Res.string.year_review_faster_body,
                gameName(page.gameId),
                difficultyName(page.gameId, page.difficulty),
                durationText(page.firstSeconds),
                durationText(page.lastSeconds),
            ),
            paper,
            reveal,
        )
    }
}

@Composable
private fun ToughestPage(page: YearPage.ToughestWin, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    PuzzlePage(
        number,
        gameName(GameId.TAKUZU),
        stringResource(Res.string.year_review_toughest_title),
        paper,
        modifier,
        board = {
            Box(it, contentAlignment = Alignment.BottomEnd) {
                TakuzuBoard(reveal, Modifier.clearAndSetSemantics { })
                SolvedStamp(reveal)
            }
        },
    ) {
        PageResult(
            stringResource(Res.string.year_review_toughest_value, gameName(page.gameId), difficultyName(page.gameId, page.difficulty)),
            stringResource(Res.string.year_review_toughest_body, page.plays, page.wins),
            paper,
            reveal,
        )
    }
}

@Composable
private fun SolvedStamp(reveal: Reveal) {
    val ink = if (LocalIsPencilTheme.current) Color(0xFF3A3A3A) else STAMP_RED
    Box(
        Modifier
            .clearAndSetSemantics { }
            .graphicsLayer {
                val stamped = reveal.at(1.35f, 0.28f)
                alpha = stamped
                rotationZ = -9f + 21f * (1f - stamped)
                scaleX = 1f + 1.4f * (1f - stamped)
                scaleY = scaleX
            }
            .background(ink, RoundedCornerShape(12.dp))
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) { BookText(stringResource(Res.string.year_review_toughest_stamp), 26.sp, BookPaper(ink, ink, Color.White, Color.White, 0f), lines = 1) }
}

@Composable
private fun StubbornPage(page: YearPage.StubbornPuzzle, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    PuzzlePage(
        number,
        gameName(GameId.ARROWESCAPE),
        stringResource(Res.string.year_review_stubborn_title),
        paper,
        modifier,
        board = { ArrowTrailBoard(reveal, it.clearAndSetSemantics { }) },
    ) {
        PageResult(
            durationText(page.seconds),
            stringResource(Res.string.year_review_stubborn_body, gameName(page.gameId), dayMonthText(page.date), durationText(page.normalSeconds)),
            paper,
            reveal,
        )
    }
}

@Composable
private fun MomentPage(page: YearPage.FavoriteMoment, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    val days = DayOfWeek.entries.map { weekdayName(it, short = true) }
    val parts = listOf(
        Res.string.year_review_part_morning,
        Res.string.year_review_part_afternoon,
        Res.string.year_review_part_evening,
        Res.string.year_review_part_night,
    ).map { stringResource(it) }
    val best = DayOfWeek.entries.filter { page.day == null || it == page.day }.map { page.part.ordinal to it.ordinal }.toSet()
    PuzzlePage(
        number,
        gameName(GameId.MINESWEEPER),
        stringResource(Res.string.year_review_moment_title),
        paper,
        modifier,
        board = { MinesweeperWeekBoard(page.solvedBySlot, best, days, parts, reveal, it.clearAndSetSemantics { }) },
    ) {
        PageResult(
            momentHeadline(page.day, page.part),
            stringResource(Res.string.year_review_moment_body, page.solvedThen, page.solved),
            paper,
            reveal,
        )
    }
}

@Composable
private fun momentHeadline(day: DayOfWeek?, part: DayPart): String = if (day == null) {
    stringResource(
        when (part) {
            DayPart.MORNING -> Res.string.year_review_most_morning
            DayPart.AFTERNOON -> Res.string.year_review_most_afternoon
            DayPart.EVENING -> Res.string.year_review_most_evening
            DayPart.NIGHT -> Res.string.year_review_most_night
        },
    )
} else {
    val moment = when (part) {
        DayPart.MORNING -> Res.string.year_review_moment_morning
        DayPart.AFTERNOON -> Res.string.year_review_moment_afternoon
        DayPart.EVENING -> Res.string.year_review_moment_evening
        DayPart.NIGHT -> Res.string.year_review_moment_night
    }
    stringResource(moment, weekdayName(day))
}

@Composable
private fun BusiestPage(page: YearPage.BusiestDay, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    PuzzlePage(
        number,
        gameName(GameId.BLOCKFILL),
        stringResource(Res.string.year_review_busiest_title),
        paper,
        modifier,
        board = { BlockFillDayBoard(page.solved, reveal, it.clearAndSetSemantics { }) },
    ) {
        PageResult(
            stringResource(Res.string.year_review_busiest_value, page.solved),
            stringResource(Res.string.year_review_busiest_body, dayMonthText(page.date), page.normalSolved),
            paper,
            reveal,
        )
    }
}

@Composable
private fun RunPage(page: YearPage.BestRun, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    PuzzlePage(
        number,
        gameName(GameId.CHIMPTEST),
        stringResource(Res.string.year_review_run_title),
        paper,
        modifier,
        board = { ChimpTestRunBoard(page.puzzles, reveal, it.clearAndSetSemantics { }) },
    ) {
        PageResult(
            stringResource(Res.string.year_review_run_value, page.puzzles),
            stringResource(Res.string.year_review_run_body, gameName(page.gameId), page.normalPuzzles),
            paper,
            reveal,
        )
    }
}

private data class Island(val value: Int, val label: String, val body: String)

@Composable
private fun EarnedPage(page: YearPage.Earned, number: Int, paper: BookPaper, reveal: Reveal, modifier: Modifier = Modifier) {
    val islands = listOfNotNull(
        page.streakDays.takeIf { it > 1 }?.let { Island(it, stringResource(Res.string.year_review_earned_streak), stringResource(Res.string.year_review_earned_streak_body)) },
        page.chapters.takeIf { it > 0 }?.let { Island(it, pluralStringResource(Res.plurals.year_review_earned_chapters, it), stringResource(Res.string.year_review_earned_chapters_body)) },
        page.badges.takeIf { it > 0 }?.let { count ->
            val latest = page.latestBadgeId?.let { badgeName(it) }
            Island(count, pluralStringResource(Res.plurals.year_review_earned_badges, count), latest?.let { stringResource(Res.string.year_review_earned_latest, it) }.orEmpty())
        },
    )
    PuzzlePage(number, gameName(GameId.HASHI), stringResource(Res.string.year_review_earned_title), paper, modifier) {
        islands.forEachIndexed { i, island -> IslandRow(island, i, islands.lastIndex, paper, reveal) }
    }
}

@Composable
private fun IslandRow(island: Island, index: Int, last: Int, paper: BookPaper, reveal: Reveal) {
    val line = MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (index < last) 148.dp else 84.dp).drawBehind {
            if (index == last) return@drawBehind
            val drawn = reveal.at(0.5f + index * 0.6f, 0.55f)
            val from = 76.dp.toPx()
            val center = 42.dp.toPx()
            if (drawn > 0f) {
                listOf(-10, 10).forEach { dx ->
                    val x = center + dx.dp.toPx()
                    drawLine(line, Offset(x, from), Offset(x, from + (size.height - from + 8.dp.toPx()) * drawn), 4.dp.toPx())
                }
            }
        },
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(
            Modifier
                .size(84.dp)
                .graphicsLayer {
                    val shown = reveal.at(0.2f + index * 0.6f, 0.32f)
                    alpha = shown
                    scaleX = 0.3f + 0.7f * shown
                    scaleY = scaleX
                }
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            val onPrimary = MaterialTheme.colorScheme.onPrimary
            BookText(island.value.toString(), if (island.value > 99) 28.sp else 36.sp, paper.copy(ink = onPrimary), lines = 1)
        }
        Column(Modifier.weight(1f).padding(top = 14.dp)) {
            BookText(island.label, 21.sp, paper)
            if (island.body.isNotEmpty()) BookText(island.body, 16.sp, paper, Modifier.padding(top = 2.dp), weight = FontWeight.Medium, soft = true)
        }
    }
}
