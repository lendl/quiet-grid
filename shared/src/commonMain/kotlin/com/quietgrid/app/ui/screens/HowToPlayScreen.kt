package com.quietgrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.quietgrid.app.core.GameId
import com.quietgrid.app.games.GameRegistry
import com.quietgrid.app.ui.howtoplay.Accordion
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.how_to_play_icon_forfeit_description
import com.quietgrid.shared.resources.how_to_play_icon_forfeit_label
import com.quietgrid.shared.resources.how_to_play_icon_hint_description
import com.quietgrid.shared.resources.how_to_play_icon_hint_label
import com.quietgrid.shared.resources.how_to_play_icon_shuffle_description
import com.quietgrid.shared.resources.how_to_play_icon_shuffle_label
import com.quietgrid.shared.resources.how_to_play_in_game_icons_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HowToPlayScreen(gameId: GameId) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        GameRegistry.of(gameId).HowToPlay()

        HorizontalDivider(Modifier.padding(vertical = 20.dp))
        InGameIconsAccordion(gameId)
    }
}

@Composable
private fun InGameIconsAccordion(gameId: GameId) {
    Accordion(stringResource(Res.string.how_to_play_in_game_icons_title)) {
        if (GameRegistry.of(gameId).capabilities.hints) {
            InGameIconRow(Icons.Outlined.Lightbulb, Res.string.how_to_play_icon_hint_label, Res.string.how_to_play_icon_hint_description)
        }
        InGameIconRow(Icons.Outlined.Flag, Res.string.how_to_play_icon_forfeit_label, Res.string.how_to_play_icon_forfeit_description)
        if (gameId == GameId.THEMECLEAR) {
            InGameIconRow(Icons.Filled.Shuffle, Res.string.how_to_play_icon_shuffle_label, Res.string.how_to_play_icon_shuffle_description)
        }
    }
}

@Composable
private fun InGameIconRow(icon: ImageVector, labelRes: StringResource, descriptionRes: StringResource) {
    Row(Modifier.padding(vertical = 7.dp)) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(stringResource(labelRes), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(descriptionRes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
