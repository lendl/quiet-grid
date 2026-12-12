package com.quietgrid.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.core.GameId
import com.quietgrid.app.data.AppSettings
import com.quietgrid.app.data.GameToggle
import com.quietgrid.app.data.ScreenRotation
import com.quietgrid.app.data.toggleDefault
import com.quietgrid.app.games.GameRegistry
import com.quietgrid.app.platform.smallestScreenWidthDp
import com.quietgrid.app.ui.play.isPhoneDevice
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.game_settings_play_default
import com.quietgrid.shared.resources.game_settings_play_note
import com.quietgrid.shared.resources.game_settings_play_off
import com.quietgrid.shared.resources.game_settings_play_on
import com.quietgrid.shared.resources.game_settings_play_portrait_only
import com.quietgrid.shared.resources.game_settings_play_reset
import com.quietgrid.shared.resources.game_settings_play_start_mode_detail
import com.quietgrid.shared.resources.game_settings_play_start_mode_label
import com.quietgrid.shared.resources.game_settings_play_title
import com.quietgrid.shared.resources.settings_confirm_end_detail
import com.quietgrid.shared.resources.settings_confirm_end_label
import com.quietgrid.shared.resources.settings_haptics_detail
import com.quietgrid.shared.resources.settings_haptics_label
import com.quietgrid.shared.resources.settings_keep_screen_on_detail
import com.quietgrid.shared.resources.settings_keep_screen_on_label
import com.quietgrid.shared.resources.settings_left_handed_detail
import com.quietgrid.shared.resources.settings_left_handed_label
import com.quietgrid.shared.resources.settings_pinch_zoom_detail
import com.quietgrid.shared.resources.settings_pinch_zoom_label
import com.quietgrid.shared.resources.settings_reduce_motion_detail
import com.quietgrid.shared.resources.settings_reduce_motion_label
import com.quietgrid.shared.resources.settings_screen_rotation_auto
import com.quietgrid.shared.resources.settings_screen_rotation_label
import com.quietgrid.shared.resources.settings_screen_rotation_landscape
import com.quietgrid.shared.resources.settings_screen_rotation_portrait
import com.quietgrid.shared.resources.settings_show_hints_detail
import com.quietgrid.shared.resources.settings_show_hints_label
import com.quietgrid.shared.resources.settings_show_mistakes_detail
import com.quietgrid.shared.resources.settings_show_mistakes_label
import com.quietgrid.shared.resources.settings_show_timer_in_play_detail
import com.quietgrid.shared.resources.settings_show_timer_in_play_label
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

val ScreenRotation.labelRes: StringResource
    get() = when (this) {
        ScreenRotation.AUTO -> Res.string.settings_screen_rotation_auto
        ScreenRotation.PORTRAIT -> Res.string.settings_screen_rotation_portrait
        ScreenRotation.LANDSCAPE -> Res.string.settings_screen_rotation_landscape
    }

val GameToggle.labelRes: StringResource
    get() = when (this) {
        GameToggle.TIMER -> Res.string.settings_show_timer_in_play_label
        GameToggle.HINTS -> Res.string.settings_show_hints_label
        GameToggle.KEEP_SCREEN_ON -> Res.string.settings_keep_screen_on_label
        GameToggle.HAPTICS -> Res.string.settings_haptics_label
        GameToggle.MISTAKES -> Res.string.settings_show_mistakes_label
        GameToggle.REDUCE_MOTION -> Res.string.settings_reduce_motion_label
        GameToggle.LEFT_HANDED -> Res.string.settings_left_handed_label
        GameToggle.PINCH_ZOOM -> Res.string.settings_pinch_zoom_label
        GameToggle.CONFIRM_END -> Res.string.settings_confirm_end_label
    }

val GameToggle.detailRes: StringResource
    get() = when (this) {
        GameToggle.TIMER -> Res.string.settings_show_timer_in_play_detail
        GameToggle.HINTS -> Res.string.settings_show_hints_detail
        GameToggle.KEEP_SCREEN_ON -> Res.string.settings_keep_screen_on_detail
        GameToggle.HAPTICS -> Res.string.settings_haptics_detail
        GameToggle.MISTAKES -> Res.string.settings_show_mistakes_detail
        GameToggle.REDUCE_MOTION -> Res.string.settings_reduce_motion_detail
        GameToggle.LEFT_HANDED -> Res.string.settings_left_handed_detail
        GameToggle.PINCH_ZOOM -> Res.string.settings_pinch_zoom_detail
        GameToggle.CONFIRM_END -> Res.string.settings_confirm_end_detail
    }

private fun GameToggle.appliesTo(gameId: GameId): Boolean = when (this) {
    GameToggle.HINTS -> GameRegistry.of(gameId).capabilities.hints
    GameToggle.MISTAKES -> GameRegistry.of(gameId).capabilities.mistakeCheck
    GameToggle.PINCH_ZOOM -> GameRegistry.of(gameId).capabilities.pinchZoom
    else -> true
}

private fun togglesFor(gameId: GameId): List<GameToggle> = GameToggle.entries.filter { it.appliesTo(gameId) }

private data class PreferenceOption(val label: String, val selected: Boolean, val onSelect: () -> Unit)

@Composable
fun GamePreferencesSection(gameId: GameId, modifier: Modifier = Modifier) {
    val graph = LocalAppGraph.current
    val scope = rememberCoroutineScope()
    val settings by graph.settingsRepository.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val overridesFlow = remember(gameId) { graph.gamePreferencesRepository.overrides(gameId) }
    val overrides by overridesFlow.collectAsStateWithLifecycle(initialValue = null)
    val current = overrides ?: return
    val gamePreferences = graph.gamePreferencesRepository
    val onLabel = stringResource(Res.string.game_settings_play_on)
    val offLabel = stringResource(Res.string.game_settings_play_off)
    val portraitOnlyOnPhone = GameRegistry.of(gameId).capabilities.phonePortraitOnly &&
        isPhoneDevice(smallestScreenWidthDp())

    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(Res.string.game_settings_play_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = { scope.launch { gamePreferences.clear(gameId) } },
                enabled = !current.isEmpty,
            ) {
                Text(stringResource(Res.string.game_settings_play_reset))
            }
        }
        Text(
            stringResource(Res.string.game_settings_play_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )

        val startModes = GameRegistry.of(gameId).startInputModes
        if (startModes.isNotEmpty()) {
            val startModeLabels = startModes.associate { it.key to stringResource(it.labelRes) }
            val selectedKey = current.startInputMode?.takeIf { it in startModeLabels } ?: startModes.first().key
            PreferenceChoiceRow(
                label = stringResource(Res.string.game_settings_play_start_mode_label),
                detail = stringResource(Res.string.game_settings_play_start_mode_detail),
                value = startModeLabels.getValue(selectedKey),
                options = startModes.mapIndexed { index, mode ->
                    PreferenceOption(startModeLabels.getValue(mode.key), mode.key == selectedKey) {
                        scope.launch { gamePreferences.setStartInputMode(gameId, if (index == 0) null else mode.key) }
                    }
                },
            )
        }

        togglesFor(gameId).forEach { toggle ->
            val override = current.toggles[toggle]
            val defaultLabel = stringResource(
                Res.string.game_settings_play_default,
                if (settings.toggleDefault(toggle)) onLabel else offLabel,
            )
            fun select(value: Boolean?) {
                scope.launch { gamePreferences.setToggle(gameId, toggle, value) }
            }
            PreferenceChoiceRow(
                label = stringResource(toggle.labelRes),
                detail = stringResource(toggle.detailRes),
                value = when (override) {
                    null -> defaultLabel
                    true -> onLabel
                    false -> offLabel
                },
                options = listOf(
                    PreferenceOption(defaultLabel, override == null) { select(null) },
                    PreferenceOption(onLabel, override == true) { select(true) },
                    PreferenceOption(offLabel, override == false) { select(false) },
                ),
            )
        }

        val rotationDefaultLabel = stringResource(
            Res.string.game_settings_play_default,
            stringResource(settings.screenRotation.labelRes),
        )
        val rotationLabels = ScreenRotation.entries.associateWith { stringResource(it.labelRes) }
        PreferenceChoiceRow(
            label = stringResource(Res.string.settings_screen_rotation_label),
            detail = if (portraitOnlyOnPhone) stringResource(Res.string.game_settings_play_portrait_only) else null,
            enabled = !portraitOnlyOnPhone,
            value = current.rotation?.let { rotationLabels.getValue(it) } ?: rotationDefaultLabel,
            options = listOf(
                PreferenceOption(rotationDefaultLabel, current.rotation == null) {
                    scope.launch { gamePreferences.setRotation(gameId, null) }
                },
            ) + ScreenRotation.entries.map { rotation ->
                PreferenceOption(rotationLabels.getValue(rotation), current.rotation == rotation) {
                    scope.launch { gamePreferences.setRotation(gameId, rotation) }
                }
            },
        )
    }
}

@Composable
private fun PreferenceChoiceRow(
    label: String,
    value: String,
    options: List<PreferenceOption>,
    detail: String? = null,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { expanded = true }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyLarge)
                if (detail != null) {
                    Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (enabled) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    trailingIcon = {
                        if (option.selected) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    onClick = {
                        expanded = false
                        option.onSelect()
                    },
                )
            }
        }
    }
}
