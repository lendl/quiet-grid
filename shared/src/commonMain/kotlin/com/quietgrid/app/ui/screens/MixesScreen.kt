package com.quietgrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.mix.Mix
import com.quietgrid.app.core.mix.knownGameIds
import com.quietgrid.app.ui.components.AccountIconButton
import com.quietgrid.app.ui.components.pressScale
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.mix_card_game_count
import com.quietgrid.shared.resources.mix_new_content_description
import com.quietgrid.shared.resources.mix_play_button
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val MIX_LIST_MAX_WIDTH = 640.dp

@Composable
fun MixesScreen(
    mixes: List<Mix>,
    onPlay: (Mix) -> Unit,
    onEdit: (String) -> Unit,
    onNewMix: () -> Unit,
    onOpenAccount: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            AccountIconButton(onOpenAccount)
            val interactionSource = remember { MutableInteractionSource() }
            IconButton(
                onClick = onNewMix,
                interactionSource = interactionSource,
                modifier = Modifier.pressScale(interactionSource),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.mix_new_content_description))
            }
        }

        if (mixes.isEmpty()) {
            MixesEmptyState(onNewMix = onNewMix, modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                Modifier.widthIn(max = MIX_LIST_MAX_WIDTH).align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(mixes, key = { it.id }) { mix ->
                    MixListRow(mix = mix, onPlay = { onPlay(mix) }, onEdit = { onEdit(mix.id) })
                }
            }
        }
    }
}

@Composable
private fun MixListRow(mix: Mix, onPlay: () -> Unit, onEdit: () -> Unit) {
    val gameIds = remember(mix.entries) { mix.knownGameIds() }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onEdit)
            .padding(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(mix.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    pluralStringResource(Res.plurals.mix_card_game_count, gameIds.size, gameIds.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            if (gameIds.isNotEmpty()) {
                val interactionSource = remember { MutableInteractionSource() }
                FilledTonalButton(
                    onClick = onPlay,
                    interactionSource = interactionSource,
                    modifier = Modifier.pressScale(interactionSource),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(Res.string.mix_play_button), modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
        if (gameIds.isNotEmpty()) {
            MixGameIconStack(gameIds, iconSize = 32.dp, modifier = Modifier.padding(top = 12.dp))
            MixShareBar(mix.entries, modifier = Modifier.padding(top = 12.dp))
        }
    }
}
