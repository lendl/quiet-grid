package com.quietgrid.app.ui.yearreview

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.yearreview.GamePlays
import com.quietgrid.app.core.yearreview.YearReview
import com.quietgrid.app.games.GameRegistry
import com.quietgrid.app.ui.components.GameIcon
import com.quietgrid.app.ui.theme.rememberPlusJakartaSans
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.year_review_badges
import com.quietgrid.shared.resources.year_review_card_brand
import com.quietgrid.shared.resources.year_review_card_find
import com.quietgrid.shared.resources.year_review_card_footer
import com.quietgrid.shared.resources.year_review_chapters
import com.quietgrid.shared.resources.year_review_days
import com.quietgrid.shared.resources.year_review_fact_badge
import com.quietgrid.shared.resources.year_review_fact_chapters
import com.quietgrid.shared.resources.year_review_fact_streak
import com.quietgrid.shared.resources.year_review_fact_time
import com.quietgrid.shared.resources.year_review_fact_toughest
import com.quietgrid.shared.resources.year_review_fact_win_rate
import com.quietgrid.shared.resources.year_review_most_played
import com.quietgrid.shared.resources.year_review_on_days
import com.quietgrid.shared.resources.year_review_solved_label
import com.quietgrid.shared.resources.year_review_times
import com.quietgrid.shared.resources.year_review_title
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

const val CARD_WIDTH_DP = 360f
const val SHOWN_TIME_MIN_SECONDS = 600L

private const val WIN_RATE_SHOWN_FROM = 50
private const val STREAK_SHOWN_FROM = 3
private const val TILES_PER_ROW = 2
private const val TILE_ROWS = 3
private const val PAPER_TINT = 0.28f
private val CARD_VIOLET = Color(0xFF5B35D5)
private val CARD_INK = Color(0xFF2A1468)
private val CARD_SOFT = Color(0xFF57498A)
private val CARD_LILAC = Color(0xFFE4DAFF)
private val DIGIT_COLORS = listOf(BLOCK_YELLOW, BLOCK_CYAN, BLOCK_ORANGE, BLOCK_GREEN)

private data class CardFact(val icon: ImageVector, val tint: Color, val value: String, val label: String)

private fun cardPaper(gameId: GameId): Color = lerp(Color.White, GameRegistry.of(gameId).iconHue, PAPER_TINT)

@Composable
fun YearShareCard(review: YearReview, modifier: Modifier = Modifier) {
    val facts = cardFacts(review)
    Column(modifier.fillMaxSize().background(cardPaper(review.topGames.first().gameId))) {
        CardTop(review)
        Column(Modifier.weight(1f).fillMaxWidth().padding(start = 26.dp, end = 26.dp, top = 11.dp, bottom = 10.dp)) {
            CardText(stringResource(Res.string.year_review_most_played), 11.5f, CARD_INK)
            MostPlayed(review.topGames, Modifier.padding(top = 7.dp))
            FactTiles(facts, Modifier.weight(1f).padding(top = 14.dp, bottom = 7.dp))
            CardText(stringResource(Res.string.year_review_card_find), 12.5f, CARD_INK)
            CardText(stringResource(Res.string.year_review_card_footer), 10f, CARD_SOFT, weight = FontWeight.SemiBold)
        }
    }
}

private const val SMALLEST_TEXT_SHARE = 0.65f

@Composable
private fun CardText(text: String, size: Float, color: Color, modifier: Modifier = Modifier, weight: FontWeight = FontWeight.ExtraBold, lines: Int = 1) {
    Text(
        text,
        modifier = modifier,
        color = color,
        autoSize = TextAutoSize.StepBased(minFontSize = (size * SMALLEST_TEXT_SHARE).sp, maxFontSize = size.sp, stepSize = 0.25.sp),
        maxLines = lines,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(fontFamily = rememberPlusJakartaSans(), fontWeight = weight, fontSize = size.sp, lineHeight = (size * 1.25f).sp, letterSpacing = (size * -0.015f).sp),
    )
}

@Composable
private fun CardTop(review: YearReview) {
    Column(Modifier.fillMaxWidth().height(170.dp).background(CARD_VIOLET).padding(start = 26.dp, end = 20.dp, top = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            QuietGridLogo(Modifier.size(38.dp))
            Column {
                CardText(stringResource(Res.string.year_review_card_brand), 18f, Color.White)
                CardText(stringResource(Res.string.year_review_title, review.year), 11.5f, CARD_LILAC, weight = FontWeight.Bold)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            val digits = review.solved.toString()
            val block = minOf(12f, 168f / (digits.length * DIGIT_PITCH - 1)).dp
            BlockNumber(digits, block)
            Column(Modifier.weight(1f)) {
                CardText(pluralStringResource(Res.plurals.year_review_solved_label, review.solved), if (digits.length > 2) 15f else 19f, Color.White, lines = 2)
                CardText(pluralStringResource(Res.plurals.year_review_on_days, review.daysPlayed, review.daysPlayed), 13f, CARD_LILAC, weight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BlockNumber(digits: String, block: Dp) {
    Canvas(Modifier.size(block * (digits.length * DIGIT_PITCH - 1), block * DIGIT_HEIGHT)) {
        val size = block.toPx()
        digits.forEachIndexed { n, digit ->
            digitRows(digit).forEachIndexed { r, row ->
                row.forEachIndexed { c, on ->
                    if (on == '1') drawBevelledBlock(DIGIT_COLORS[n % DIGIT_COLORS.size], (n * DIGIT_PITCH + c) * size, r * size, size)
                }
            }
        }
    }
}

@Composable
private fun MostPlayed(games: List<GamePlays>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        games.forEach { game ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GameIcon(game.gameId, size = 34.dp)
                Column(Modifier.weight(1f)) {
                    CardText(gameName(game.gameId), 10.5f, CARD_INK, lines = 2)
                    CardText(pluralStringResource(Res.plurals.year_review_times, game.plays, game.plays), 10f, CARD_SOFT, weight = FontWeight.SemiBold)
                }
            }
        }
        if (games.size == 1) Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun FactTiles(facts: List<CardFact>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(TILE_ROWS) { row ->
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(TILES_PER_ROW) { column ->
                    val fact = facts.getOrNull(row * TILES_PER_ROW + column)
                    if (fact == null) Spacer(Modifier.weight(1f)) else FactTile(fact, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
    }
}

@Composable
private fun FactTile(fact: CardFact, modifier: Modifier = Modifier) {
    Column(modifier.background(Color.White, RoundedCornerShape(10.dp)).padding(horizontal = 11.dp), verticalArrangement = Arrangement.Center) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CardText(fact.value, 15f, CARD_INK, Modifier.weight(1f))
            Icon(fact.icon, contentDescription = null, tint = fact.tint, modifier = Modifier.size(18.dp))
        }
        CardText(fact.label, 9.5f, CARD_SOFT, weight = FontWeight.SemiBold)
    }
}

@Composable
private fun cardFacts(review: YearReview): List<CardFact> {
    val earned = review.earned
    return listOfNotNull(
        review.secondsPlayed.takeIf { it >= SHOWN_TIME_MIN_SECONDS }
            ?.let { CardFact(Icons.Filled.Schedule, CARD_VIOLET, playTimeText(it), stringResource(Res.string.year_review_fact_time)) },
        review.winRatePercent?.takeIf { it >= WIN_RATE_SHOWN_FROM }
            ?.let { CardFact(Icons.Filled.CheckCircle, CARD_VIOLET, "$it%", stringResource(Res.string.year_review_fact_win_rate)) },
        earned.streakDays.takeIf { it >= STREAK_SHOWN_FROM }
            ?.let { CardFact(Icons.Filled.LocalFireDepartment, BLOCK_ORANGE, pluralStringResource(Res.plurals.year_review_days, it, it), stringResource(Res.string.year_review_fact_streak)) },
        earned.badges.takeIf { it > 0 }?.let { count ->
            val latest = earned.latestBadgeId?.let { badgeName(it) }
            CardFact(
                Icons.Filled.MilitaryTech,
                BLOCK_YELLOW,
                pluralStringResource(Res.plurals.year_review_badges, count, count),
                latest?.let { stringResource(Res.string.year_review_fact_badge, it) }.orEmpty(),
            )
        },
        earned.chapters.takeIf { it > 0 }
            ?.let { CardFact(Icons.Filled.Map, Color(0xFF22A7CC), pluralStringResource(Res.plurals.year_review_chapters, it, it), stringResource(Res.string.year_review_fact_chapters)) },
        review.toughestWin?.let { CardFact(Icons.Filled.Flag, BLOCK_RED, gameName(it.gameId), stringResource(Res.string.year_review_fact_toughest)) },
    )
}
