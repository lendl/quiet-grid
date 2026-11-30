package com.quietgrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.difficultyColor
import com.quietgrid.app.core.mix.MixEntry
import com.quietgrid.app.core.mix.MixEntryMode
import com.quietgrid.app.core.mix.entrySharePercent
import com.quietgrid.app.games.gameDifficultyLabelRes
import com.quietgrid.app.ui.components.EmptyPageExampleCard
import com.quietgrid.app.ui.components.EmptyPageLayout
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.mix_empty_add_hint
import com.quietgrid.shared.resources.mix_empty_body
import com.quietgrid.shared.resources.mix_empty_create
import com.quietgrid.shared.resources.mix_empty_example_label
import com.quietgrid.shared.resources.mix_empty_example_name
import com.quietgrid.shared.resources.mix_empty_next_up
import com.quietgrid.shared.resources.mix_empty_title
import com.quietgrid.shared.resources.mix_share_percent
import org.jetbrains.compose.resources.stringResource

private data class ExampleMixRow(val gameId: GameId, val difficulty: Difficulty, val weight: Int)

private val exampleMixRows = listOf(
    ExampleMixRow(GameId.SUDOKU, Difficulty.MEDIUM, 5),
    ExampleMixRow(GameId.TAKUZU, Difficulty.EASY, 3),
    ExampleMixRow(GameId.WORDSEARCH, Difficulty.HARD, 2),
)

private const val EXAMPLE_NEXT_UP_INDEX = 1

@Composable
fun MixesEmptyState(onNewMix: () -> Unit, modifier: Modifier = Modifier) {
    EmptyPageLayout(
        title = stringResource(Res.string.mix_empty_title),
        body = stringResource(Res.string.mix_empty_body),
        actionLabel = stringResource(Res.string.mix_empty_create),
        actionIcon = Icons.Filled.Add,
        onAction = onNewMix,
        modifier = modifier,
        footnote = stringResource(Res.string.mix_empty_add_hint),
        example = { ExampleMixCard() },
    )
}

@Composable
private fun ExampleMixCard() {
    val entries = exampleMixRows.map {
        MixEntry(gameId = it.gameId.key, mode = MixEntryMode.PUZZLE, difficulty = it.difficulty.key, weight = it.weight)
    }
    EmptyPageExampleCard(
        name = stringResource(Res.string.mix_empty_example_name),
        label = stringResource(Res.string.mix_empty_example_label),
    ) {
        exampleMixRows.forEachIndexed { index, row ->
            ExampleMixShareRow(
                row = row,
                sharePercent = entrySharePercent(entries[index], entries),
                highlighted = index == EXAMPLE_NEXT_UP_INDEX,
            )
        }
        val nextUp = exampleMixRows[EXAMPLE_NEXT_UP_INDEX]
        Row(
            Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.Shuffle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                stringResource(
                    Res.string.mix_empty_next_up,
                    stringResource(GameCatalog.get(nextUp.gameId).titleRes),
                    stringResource(gameDifficultyLabelRes(nextUp.gameId, nextUp.difficulty)),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExampleMixShareRow(row: ExampleMixRow, sharePercent: Int, highlighted: Boolean) {
    val rowShape = RoundedCornerShape(10.dp)
    val contentColor = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val rowModifier = if (highlighted) {
        Modifier.background(MaterialTheme.colorScheme.primaryContainer, rowShape)
    } else {
        Modifier
    }
    Row(
        rowModifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(GameCatalog.get(row.gameId).titleRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor,
                )
                Text(
                    stringResource(gameDifficultyLabelRes(row.gameId, row.difficulty)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.75f),
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(3.dp)),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(sharePercent / 100f)
                        .fillMaxHeight()
                        .background(difficultyColor(row.difficulty), RoundedCornerShape(3.dp)),
                )
            }
        }
        Text(
            stringResource(Res.string.mix_share_percent, sharePercent),
            style = MaterialTheme.typography.bodySmall,
            color = contentColor,
            textAlign = TextAlign.End,
            modifier = Modifier.width(36.dp),
        )
    }
}
