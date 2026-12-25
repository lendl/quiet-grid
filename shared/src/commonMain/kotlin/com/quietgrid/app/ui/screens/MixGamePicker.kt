package com.quietgrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameCategory
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.GameMeta
import com.quietgrid.app.core.difficultyColor
import com.quietgrid.app.core.mix.MixEntry
import com.quietgrid.app.core.mix.MixEntryMode
import com.quietgrid.app.core.mix.MixEntryOption
import com.quietgrid.app.core.mix.allModeOptionsFor
import com.quietgrid.app.core.mix.entrySharePercent
import com.quietgrid.app.core.mix.gameSharePercent
import com.quietgrid.app.games.gameDifficultyLabelRes
import com.quietgrid.app.ui.components.GameIcon
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_all
import com.quietgrid.shared.resources.mix_entry_challenger_chip
import com.quietgrid.shared.resources.mix_entry_decrease_content_description
import com.quietgrid.shared.resources.mix_entry_increase_content_description
import com.quietgrid.shared.resources.mix_game_share_of_mix
import com.quietgrid.shared.resources.mix_in_this_mix
import com.quietgrid.shared.resources.mix_remove_game
import com.quietgrid.shared.resources.mix_share_percent
import com.quietgrid.shared.resources.mix_sheet_hint
import com.quietgrid.shared.resources.mix_sheet_not_in_mix
import org.jetbrains.compose.resources.stringResource

private val CHECK_BADGE_OVERHANG = 6.dp

private val GRID_MAX_ICON_SIZE = 80.dp

private val CHECK_BADGE_SIZE = 24.dp

private val SHEET_ICON_SIZE = 56.dp

@Composable
internal fun CategoryChips(selected: GameCategory?, onSelect: (GameCategory?) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text(stringResource(Res.string.common_all)) },
        )
        GameCategory.entries.forEach { category ->
            FilterChip(
                selected = selected == category,
                onClick = { onSelect(category) },
                label = { Text(stringResource(category.labelRes)) },
            )
        }
    }
}

@Composable
internal fun MixGameGrid(
    games: List<GameMeta>,
    gameIdsInMix: Set<GameId>,
    onOpenGame: (GameId) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val layout = gamesGridLayout(maxWidth)
        Column(verticalArrangement = Arrangement.spacedBy(layout.spacing + 4.dp)) {
            games.chunked(layout.columns).forEach { rowGames ->
                Row(horizontalArrangement = Arrangement.spacedBy(layout.spacing)) {
                    rowGames.forEach { meta ->
                        Box(Modifier.weight(1f)) {
                            MixGameTile(meta, layout, inMix = meta.id in gameIdsInMix, onClick = { onOpenGame(meta.id) })
                        }
                    }
                    repeat(layout.columns - rowGames.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun MixGameTile(meta: GameMeta, layout: GamesGridLayout, inMix: Boolean, onClick: () -> Unit) {
    val inMixLabel = stringResource(Res.string.mix_in_this_mix)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                selected = inMix
                if (inMix) contentDescription = inMixLabel
            }
            .padding(top = 4.dp + CHECK_BADGE_OVERHANG, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val iconSize = min(maxWidth - CHECK_BADGE_OVERHANG * 2, min(layout.maxIconSize, GRID_MAX_ICON_SIZE))
            Box {
                GameIcon(meta.id, size = iconSize)
                if (inMix) {
                    InMixBadge(Modifier.align(Alignment.TopEnd).offset(x = CHECK_BADGE_OVERHANG, y = -CHECK_BADGE_OVERHANG))
                }
            }
        }
        Text(
            stringResource(meta.titleRes),
            style = (if (layout.largeLabels) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium)
                .copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun InMixBadge(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(CHECK_BADGE_SIZE)
            .background(MaterialTheme.colorScheme.background, CircleShape)
            .padding(2.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Filled.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
internal fun MixGameSheet(
    gameId: GameId,
    allEntries: List<MixEntry>,
    onSetOption: (MixEntryOption, Boolean) -> Unit,
    onStepWeight: (MixEntry, Int) -> Unit,
    onRemoveGame: () -> Unit,
) {
    val inMix = allEntries.any { it.gameId == gameId.key }
    val options = remember(gameId) { allModeOptionsFor(gameId) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GameIcon(gameId, size = SHEET_ICON_SIZE)
            Column(Modifier.weight(1f)) {
                Text(stringResource(GameCatalog.get(gameId).titleRes), style = MaterialTheme.typography.titleLarge)
                Text(
                    if (inMix) {
                        stringResource(Res.string.mix_game_share_of_mix, gameSharePercent(gameId.key, allEntries))
                    } else {
                        stringResource(Res.string.mix_sheet_not_in_mix)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            stringResource(Res.string.mix_sheet_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        )
        options.forEachIndexed { index, option ->
            if (index > 0) HorizontalDivider()
            val entry = allEntries.firstOrNull { it.gameId == gameId.key && it.mode == option.mode && it.difficulty == option.difficulty }
            MixOptionRow(
                gameId = gameId,
                option = option,
                entry = entry,
                sharePercent = entry?.let { entrySharePercent(it, allEntries) },
                onToggle = { include -> onSetOption(option, include) },
                onStepWeight = { delta -> entry?.let { onStepWeight(it, delta) } },
            )
        }
        if (inMix) {
            TextButton(onClick = onRemoveGame, modifier = Modifier.padding(top = 8.dp)) {
                Text(stringResource(Res.string.mix_remove_game), color = MaterialTheme.colorScheme.error)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MixOptionRow(
    gameId: GameId,
    option: MixEntryOption,
    entry: MixEntry?,
    sharePercent: Int?,
    onToggle: (Boolean) -> Unit,
    onStepWeight: (Int) -> Unit,
) {
    val included = entry != null
    Row(
        Modifier.fillMaxWidth().height(64.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(10.dp).background(mixOptionColor(option), CircleShape))
        Text(
            mixOptionLabel(gameId, option),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        if (entry != null && sharePercent != null) {
            IconButton(onClick = { onStepWeight(-1) }, enabled = entry.weight > 1) {
                Icon(Icons.Filled.Remove, contentDescription = stringResource(Res.string.mix_entry_decrease_content_description))
            }
            Text(
                stringResource(Res.string.mix_share_percent, sharePercent),
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 40.dp),
            )
            IconButton(onClick = { onStepWeight(1) }, enabled = entry.weight < MAX_MIX_ENTRY_WEIGHT) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.mix_entry_increase_content_description))
            }
        }
        Switch(checked = included, onCheckedChange = onToggle, modifier = Modifier.testTag(mixOptionSwitchTestTag(option)))
    }
}

@Composable
private fun mixOptionColor(option: MixEntryOption) = if (option.mode == MixEntryMode.CHALLENGER) {
    MaterialTheme.colorScheme.primary
} else {
    difficultyColor(Difficulty.entries.firstOrNull { it.key == option.difficulty } ?: Difficulty.EASY)
}

@Composable
private fun mixOptionLabel(gameId: GameId, option: MixEntryOption): String = if (option.mode == MixEntryMode.CHALLENGER) {
    stringResource(Res.string.mix_entry_challenger_chip)
} else {
    val difficulty = Difficulty.entries.first { it.key == option.difficulty }
    stringResource(gameDifficultyLabelRes(gameId, difficulty))
}
