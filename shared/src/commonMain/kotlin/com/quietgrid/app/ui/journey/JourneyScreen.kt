package com.quietgrid.app.ui.journey

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.journey.JOURNEY_MAX_STARS_PER_STOP
import com.quietgrid.app.games.gameDifficultyLabelRes
import com.quietgrid.app.ui.theme.celebrationGold
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.journey_card_stars
import com.quietgrid.shared.resources.journey_chapter
import com.quietgrid.shared.resources.journey_chapter_complete
import com.quietgrid.shared.resources.journey_chapter_description
import com.quietgrid.shared.resources.journey_chapter_in_progress
import com.quietgrid.shared.resources.journey_chapter_open
import com.quietgrid.shared.resources.journey_chapter_stop_count
import com.quietgrid.shared.resources.journey_chapter_tiers
import com.quietgrid.shared.resources.journey_map_star_count
import com.quietgrid.shared.resources.journey_mastered_badge
import com.quietgrid.shared.resources.journey_open_note
import com.quietgrid.shared.resources.play_info_separator
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun JourneyScreen(gameId: GameId, onOpenChapter: (Int) -> Unit, onOpenMastered: () -> Unit = {}) {
    val viewModel = journeyViewModel()
    val state by remember(viewModel, gameId) { viewModel.state(gameId) }.collectAsStateWithLifecycle(initialValue = null)
    val current = state ?: return
    val chapters = remember(current.rows) { journeyChapterSummaries(current.rows) }
    JourneyChapterList(
        gameId = gameId,
        chapters = chapters,
        onOpenChapter = onOpenChapter,
        masteredSummary = current.summary.takeIf { current.mastered },
        onOpenMastered = onOpenMastered,
    )
}

@Composable
fun JourneyChapterList(
    gameId: GameId,
    chapters: List<JourneyChapterSummary>,
    onOpenChapter: (Int) -> Unit,
    masteredSummary: JourneySummary? = null,
    onOpenMastered: () -> Unit = {},
) {
    val listState = rememberLazyListState()
    var positioned by rememberSaveable(gameId) { mutableStateOf(false) }
    LaunchedEffect(chapters) {
        if (positioned || chapters.isEmpty()) return@LaunchedEffect
        val inProgress = chapters.indexOfFirst { it.status == JourneyChapterStatus.IN_PROGRESS }
        if (inProgress > 0) listState.scrollToItem(inProgress)
        positioned = true
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (masteredSummary != null) {
                item(key = "mastered") { JourneyMasteredRow(masteredSummary, onOpenMastered) }
            }
            item(key = "note") {
                Text(
                    stringResource(Res.string.journey_open_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
            items(chapters, key = { "chapter-${it.index}" }) { chapter ->
                JourneyChapterCard(gameId, chapter, onClick = { onOpenChapter(chapter.index) })
            }
        }
    }
}

@Composable
private fun JourneyMasteredRow(summary: JourneySummary, onClick: () -> Unit) {
    val badge = stringResource(Res.string.journey_mastered_badge)
    val stars = stringResource(Res.string.journey_card_stars, summary.stars, summary.maxStars)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics { contentDescription = "$badge, $stars" },
    ) {
        Row(
            Modifier
                .clearAndSetSemantics {}
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = celebrationGold().gold, modifier = Modifier.size(16.dp))
            Text(
                stars,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
            )
            Text(badge, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun JourneyChapterCard(gameId: GameId, chapter: JourneyChapterSummary, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val subtitle = journeyChapterSubtitle(gameId, chapter)
    val statusLabel = stringResource(
        when (chapter.status) {
            JourneyChapterStatus.COMPLETE -> Res.string.journey_chapter_complete
            JourneyChapterStatus.IN_PROGRESS -> Res.string.journey_chapter_in_progress
            JourneyChapterStatus.OPEN -> Res.string.journey_chapter_open
        },
    )
    val accent = if (chapter.status == JourneyChapterStatus.OPEN) colors.onSurfaceVariant else colors.primary
    val title = stringResource(Res.string.journey_chapter, chapter.index)
    val description = stringResource(Res.string.journey_chapter_description, chapter.index, statusLabel, chapter.stars, chapter.maxStars)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (chapter.status == JourneyChapterStatus.IN_PROGRESS) colors.surfaceContainerHighest else colors.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 92.dp)
            .semantics { contentDescription = description },
    ) {
        Row(
            Modifier
                .clearAndSetSemantics {}
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    chapter.index.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                )
            }
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(statusLabel, style = MaterialTheme.typography.labelMedium, color = accent)
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    JourneyProgressBar(
                        fraction = if (chapter.total == 0) 0f else chapter.cleared.toFloat() / chapter.total,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(14.dp),
                    )
                    Text(
                        stringResource(Res.string.journey_map_star_count, chapter.stars, chapter.maxStars),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(start = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun journeyChapterSubtitle(gameId: GameId, chapter: JourneyChapterSummary): String {
    val tierLabels = chapter.tiers.map { stringResource(gameDifficultyLabelRes(gameId, Difficulty.fromKey(it))) }
    val tiers = when {
        tierLabels.isEmpty() -> ""
        tierLabels.size == 1 -> tierLabels.first()
        else -> stringResource(Res.string.journey_chapter_tiers, tierLabels.first(), tierLabels.last())
    }
    val stopCount = pluralStringResource(Res.plurals.journey_chapter_stop_count, chapter.total, chapter.total)
    return listOf(stopCount, tiers).filter { it.isNotEmpty() }.joinToString(" " + stringResource(Res.string.play_info_separator) + " ")
}

@Composable
private fun JourneyProgressBar(fraction: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

@Composable
fun JourneyStars(stars: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(JOURNEY_MAX_STARS_PER_STOP) { index ->
            val earned = index < stars
            Icon(
                if (earned) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (earned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
