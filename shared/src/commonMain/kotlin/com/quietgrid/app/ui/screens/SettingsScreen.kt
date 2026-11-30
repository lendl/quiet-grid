package com.quietgrid.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.core.localeFlagEmoji
import com.quietgrid.app.data.AppSettings
import com.quietgrid.app.data.GameToggle
import com.quietgrid.app.data.ScreenRotation
import com.quietgrid.app.data.ThemeMode
import com.quietgrid.app.data.toggleDefault
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_cancel
import com.quietgrid.shared.resources.common_system_default
import com.quietgrid.shared.resources.settings_be_quiet_detail
import com.quietgrid.shared.resources.settings_be_quiet_label
import com.quietgrid.shared.resources.settings_be_quiet_section
import com.quietgrid.shared.resources.settings_beta_games_detail
import com.quietgrid.shared.resources.settings_beta_games_label
import com.quietgrid.shared.resources.settings_coffee
import com.quietgrid.shared.resources.settings_daily_reminder
import com.quietgrid.shared.resources.settings_daily_reminder_detail
import com.quietgrid.shared.resources.settings_daily_reminder_ok
import com.quietgrid.shared.resources.settings_daily_reminder_time
import com.quietgrid.shared.resources.settings_dark
import com.quietgrid.shared.resources.settings_dracula
import com.quietgrid.shared.resources.settings_haptics_detail
import com.quietgrid.shared.resources.settings_haptics_label
import com.quietgrid.shared.resources.settings_keep_screen_on_detail
import com.quietgrid.shared.resources.settings_keep_screen_on_label
import com.quietgrid.shared.resources.settings_language
import com.quietgrid.shared.resources.settings_language_ai_disclaimer
import com.quietgrid.shared.resources.settings_language_device_settings_detail
import com.quietgrid.shared.resources.settings_language_dutch_detail
import com.quietgrid.shared.resources.settings_language_english_detail
import com.quietgrid.shared.resources.settings_language_french_detail
import com.quietgrid.shared.resources.settings_language_german_detail
import com.quietgrid.shared.resources.settings_language_italian_detail
import com.quietgrid.shared.resources.settings_language_polish_detail
import com.quietgrid.shared.resources.settings_language_portuguese_detail
import com.quietgrid.shared.resources.settings_language_spanish_detail
import com.quietgrid.shared.resources.settings_language_system_detail
import com.quietgrid.shared.resources.settings_light
import com.quietgrid.shared.resources.settings_milestones_detail
import com.quietgrid.shared.resources.settings_milestones_label
import com.quietgrid.shared.resources.settings_nord
import com.quietgrid.shared.resources.settings_pencil
import com.quietgrid.shared.resources.settings_play_defaults_note
import com.quietgrid.shared.resources.settings_puzzle_language
import com.quietgrid.shared.resources.settings_puzzle_language_dropdown_detail
import com.quietgrid.shared.resources.settings_puzzle_language_dutch_detail
import com.quietgrid.shared.resources.settings_puzzle_language_english_detail
import com.quietgrid.shared.resources.settings_puzzle_language_french_detail
import com.quietgrid.shared.resources.settings_puzzle_language_german_detail
import com.quietgrid.shared.resources.settings_puzzle_language_italian_detail
import com.quietgrid.shared.resources.settings_puzzle_language_polish_detail
import com.quietgrid.shared.resources.settings_puzzle_language_portuguese_detail
import com.quietgrid.shared.resources.settings_puzzle_language_spanish_detail
import com.quietgrid.shared.resources.settings_puzzle_language_system_detail
import com.quietgrid.shared.resources.settings_screen_rotation_label
import com.quietgrid.shared.resources.settings_seasonal_detail
import com.quietgrid.shared.resources.settings_seasonal_label
import com.quietgrid.shared.resources.settings_show_hints_detail
import com.quietgrid.shared.resources.settings_show_hints_label
import com.quietgrid.shared.resources.settings_show_timer_in_play_detail
import com.quietgrid.shared.resources.settings_show_timer_in_play_label
import com.quietgrid.shared.resources.settings_silk
import com.quietgrid.shared.resources.settings_suggestions_detail
import com.quietgrid.shared.resources.settings_suggestions_label
import com.quietgrid.shared.resources.settings_theme
import kotlinx.coroutines.launch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import com.quietgrid.app.platform.formatShortTime
import com.quietgrid.app.platform.is24HourClock
import com.quietgrid.app.platform.rememberAppRestart
import com.quietgrid.app.platform.rememberReminderPermission
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val DARK_ICON_COLOR = Color(0xFFA78BFA)
private val LIGHT_ICON_COLOR = Color(0xFFF2B705)
private val PENCIL_ICON_COLOR = Color(0xFF1A1A1A)
private val SILK_ICON_COLOR = Color(0xFFFF7700)
private val NORD_ICON_COLOR = Color(0xFF5E81AC)
private val COFFEE_ICON_COLOR = Color(0xFFDB924C)
private val DRACULA_ICON_COLOR = Color(0xFFFF79C6)

private data class ThemeOption(val mode: ThemeMode, val labelRes: StringResource, val icon: ImageVector, val iconColor: Color?)

private val THEME_OPTIONS = listOf(
    ThemeOption(ThemeMode.SYSTEM, Res.string.common_system_default, Icons.Filled.SettingsSuggest, null),
    ThemeOption(ThemeMode.DARK, Res.string.settings_dark, Icons.Filled.DarkMode, DARK_ICON_COLOR),
    ThemeOption(ThemeMode.LIGHT, Res.string.settings_light, Icons.Filled.LightMode, LIGHT_ICON_COLOR),
    ThemeOption(ThemeMode.PENCIL, Res.string.settings_pencil, Icons.Filled.Create, PENCIL_ICON_COLOR),
    ThemeOption(ThemeMode.SILK, Res.string.settings_silk, Icons.Filled.AutoAwesome, SILK_ICON_COLOR),
    ThemeOption(ThemeMode.NORD, Res.string.settings_nord, Icons.Filled.AcUnit, NORD_ICON_COLOR),
    ThemeOption(ThemeMode.COFFEE, Res.string.settings_coffee, Icons.Filled.Coffee, COFFEE_ICON_COLOR),
    ThemeOption(ThemeMode.DRACULA, Res.string.settings_dracula, Icons.Filled.Nightlight, DRACULA_ICON_COLOR),
)

private data class LanguageOption(val tag: String, val labelRes: StringResource, val flag: String)

private val LANGUAGE_OPTIONS = listOf(
    LanguageOption("", Res.string.settings_language_system_detail, localeFlagEmoji("")),
    LanguageOption("en", Res.string.settings_language_english_detail, localeFlagEmoji("en")),
    LanguageOption("nl", Res.string.settings_language_dutch_detail, localeFlagEmoji("nl")),
    LanguageOption("de", Res.string.settings_language_german_detail, localeFlagEmoji("de")),
    LanguageOption("fr", Res.string.settings_language_french_detail, localeFlagEmoji("fr")),
    LanguageOption("es", Res.string.settings_language_spanish_detail, localeFlagEmoji("es")),
    LanguageOption("it", Res.string.settings_language_italian_detail, localeFlagEmoji("it")),
    LanguageOption("pl", Res.string.settings_language_polish_detail, localeFlagEmoji("pl")),
    LanguageOption("pt", Res.string.settings_language_portuguese_detail, localeFlagEmoji("pt")),
)

private val PUZZLE_LANGUAGE_OPTIONS = listOf(
    LanguageOption("", Res.string.settings_puzzle_language_system_detail, localeFlagEmoji("")),
    LanguageOption("en", Res.string.settings_puzzle_language_english_detail, localeFlagEmoji("en")),
    LanguageOption("nl", Res.string.settings_puzzle_language_dutch_detail, localeFlagEmoji("nl")),
    LanguageOption("de", Res.string.settings_puzzle_language_german_detail, localeFlagEmoji("de")),
    LanguageOption("fr", Res.string.settings_puzzle_language_french_detail, localeFlagEmoji("fr")),
    LanguageOption("es", Res.string.settings_puzzle_language_spanish_detail, localeFlagEmoji("es")),
    LanguageOption("it", Res.string.settings_puzzle_language_italian_detail, localeFlagEmoji("it")),
    LanguageOption("pl", Res.string.settings_puzzle_language_polish_detail, localeFlagEmoji("pl")),
    LanguageOption("pt", Res.string.settings_puzzle_language_portuguese_detail, localeFlagEmoji("pt")),
)

@Composable
fun SettingsPageScreen() {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        PreferencesSection()
    }
}

@Composable
fun PreferencesSection() {
    val graph = LocalAppGraph.current
    val scope = rememberCoroutineScope()
    val restartApp = rememberAppRestart()
    val settings by graph.settingsRepository.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    var themeMenuOpen by remember { mutableStateOf(false) }
    var languageMenuOpen by remember { mutableStateOf(false) }
    var puzzleLanguageMenuOpen by remember { mutableStateOf(false) }
    var rotationMenuOpen by remember { mutableStateOf(false) }
    val currentLanguageTag = graph.appLanguage.currentTag()

    Column(Modifier.fillMaxWidth()) {
        val selectedTheme = THEME_OPTIONS.firstOrNull { it.mode == settings.themeMode } ?: THEME_OPTIONS[0]
        Box {
            SettingsDropdownRow(
                icon = selectedTheme.icon,
                iconTint = selectedTheme.iconColor,
                label = stringResource(Res.string.settings_theme),
                value = stringResource(selectedTheme.labelRes),
                expanded = themeMenuOpen,
                onClick = { themeMenuOpen = true },
            )
            DropdownMenu(expanded = themeMenuOpen, onDismissRequest = { themeMenuOpen = false }) {
                THEME_OPTIONS.forEach { option ->
                    DropdownMenuItem(
                        leadingIcon = { Icon(option.icon, contentDescription = null, tint = option.iconColor ?: MaterialTheme.colorScheme.onSurfaceVariant) },
                        trailingIcon = {
                            if (option.mode == settings.themeMode) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        text = { Text(stringResource(option.labelRes)) },
                        onClick = {
                            themeMenuOpen = false
                            scope.launch { graph.settingsRepository.setThemeMode(option.mode) }
                        },
                    )
                }
            }
        }

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        val selectedLanguage = LANGUAGE_OPTIONS.firstOrNull { it.tag == currentLanguageTag } ?: LANGUAGE_OPTIONS[0]
        if (graph.appLanguage.pickedInSystemSettings) {
            SettingsDropdownRow(
                emoji = selectedLanguage.flag,
                label = stringResource(Res.string.settings_language),
                value = stringResource(selectedLanguage.labelRes),
                expanded = false,
                onClick = { graph.appLanguage.openSystemSettings() },
                detail = stringResource(Res.string.settings_language_device_settings_detail),
                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            )
        } else {
            Box {
                SettingsDropdownRow(
                    emoji = selectedLanguage.flag,
                    label = stringResource(Res.string.settings_language),
                    value = stringResource(selectedLanguage.labelRes),
                    expanded = languageMenuOpen,
                    onClick = { languageMenuOpen = true },
                )
                DropdownMenu(expanded = languageMenuOpen, onDismissRequest = { languageMenuOpen = false }) {
                    LANGUAGE_OPTIONS.forEach { option ->
                        DropdownMenuItem(
                            leadingIcon = { Text(option.flag, style = MaterialTheme.typography.titleMedium) },
                            trailingIcon = {
                                if (option.tag == currentLanguageTag) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            },
                            text = { Text(stringResource(option.labelRes)) },
                            onClick = {
                                languageMenuOpen = false
                                graph.appLanguage.setLanguage(option.tag)
                                restartApp()
                            },
                        )
                    }
                }
            }
        }
        Text(
            stringResource(Res.string.settings_language_ai_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        val selectedPuzzleLanguage = PUZZLE_LANGUAGE_OPTIONS.firstOrNull { it.tag == settings.puzzleLanguage } ?: PUZZLE_LANGUAGE_OPTIONS[0]
        Box {
            SettingsDropdownRow(
                emoji = selectedPuzzleLanguage.flag,
                label = stringResource(Res.string.settings_puzzle_language),
                detail = stringResource(Res.string.settings_puzzle_language_dropdown_detail),
                value = stringResource(selectedPuzzleLanguage.labelRes),
                expanded = puzzleLanguageMenuOpen,
                onClick = { puzzleLanguageMenuOpen = true },
            )
            DropdownMenu(expanded = puzzleLanguageMenuOpen, onDismissRequest = { puzzleLanguageMenuOpen = false }) {
                PUZZLE_LANGUAGE_OPTIONS.forEach { option ->
                    DropdownMenuItem(
                        leadingIcon = { Text(option.flag, style = MaterialTheme.typography.titleMedium) },
                        trailingIcon = {
                            if (option.tag == settings.puzzleLanguage) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        text = { Text(stringResource(option.labelRes)) },
                        onClick = {
                            puzzleLanguageMenuOpen = false
                            scope.launch { graph.settingsRepository.setPuzzleLanguage(option.tag) }
                        },
                    )
                }
            }
        }

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        SettingsToggleRow(
            label = stringResource(Res.string.settings_show_timer_in_play_label),
            detail = stringResource(Res.string.settings_show_timer_in_play_detail),
            checked = settings.showTimerInPlay,
            onCheckedChange = { scope.launch { graph.settingsRepository.setShowTimerInPlay(it) } },
        )

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        SettingsToggleRow(
            label = stringResource(Res.string.settings_show_hints_label),
            detail = stringResource(Res.string.settings_show_hints_detail),
            checked = settings.showHintsInPlay,
            onCheckedChange = { scope.launch { graph.settingsRepository.setShowHintsInPlay(it) } },
        )

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        Box {
            SettingsDropdownRow(
                icon = Icons.Filled.ScreenRotation,
                label = stringResource(Res.string.settings_screen_rotation_label),
                value = stringResource(settings.screenRotation.labelRes),
                expanded = rotationMenuOpen,
                onClick = { rotationMenuOpen = true },
            )
            DropdownMenu(expanded = rotationMenuOpen, onDismissRequest = { rotationMenuOpen = false }) {
                ScreenRotation.entries.forEach { rotation ->
                    DropdownMenuItem(
                        trailingIcon = {
                            if (rotation == settings.screenRotation) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        text = { Text(stringResource(rotation.labelRes)) },
                        onClick = {
                            rotationMenuOpen = false
                            scope.launch { graph.settingsRepository.setScreenRotation(rotation) }
                        },
                    )
                }
            }
        }

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        SettingsToggleRow(
            label = stringResource(Res.string.settings_keep_screen_on_label),
            detail = stringResource(Res.string.settings_keep_screen_on_detail),
            checked = settings.keepScreenOnInPlay,
            onCheckedChange = { scope.launch { graph.settingsRepository.setKeepScreenOnInPlay(it) } },
        )

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        SettingsToggleRow(
            label = stringResource(Res.string.settings_haptics_label),
            detail = stringResource(Res.string.settings_haptics_detail),
            checked = settings.hapticsEnabled,
            onCheckedChange = { scope.launch { graph.settingsRepository.setHapticsEnabled(it) } },
        )

        MORE_PLAY_DEFAULT_TOGGLES.forEach { toggle ->
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            SettingsToggleRow(
                label = stringResource(toggle.labelRes),
                detail = stringResource(toggle.detailRes),
                checked = settings.toggleDefault(toggle),
                onCheckedChange = { scope.launch { graph.settingsRepository.setPlayDefault(toggle, it) } },
            )
        }
        Text(
            stringResource(Res.string.settings_play_defaults_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        SettingsSectionHeading(stringResource(Res.string.settings_be_quiet_section))
        SettingsToggleRow(
            label = stringResource(Res.string.settings_be_quiet_label),
            detail = stringResource(Res.string.settings_be_quiet_detail),
            checked = settings.beQuiet,
            onCheckedChange = { scope.launch { graph.settingsRepository.setBeQuiet(it) } },
        )
        SettingsToggleRow(
            label = stringResource(Res.string.settings_suggestions_label),
            detail = stringResource(Res.string.settings_suggestions_detail),
            checked = settings.suggestionsEnabled,
            enabled = !settings.beQuiet,
            onCheckedChange = { scope.launch { graph.settingsRepository.setSuggestionsEnabled(it) } },
        )
        SettingsToggleRow(
            label = stringResource(Res.string.settings_milestones_label),
            detail = stringResource(Res.string.settings_milestones_detail),
            checked = settings.showMilestones,
            enabled = !settings.beQuiet,
            onCheckedChange = { scope.launch { graph.settingsRepository.setMilestonesEnabled(it) } },
        )

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        DailyReminderSettings(settings)

        HorizontalDivider(Modifier.padding(vertical = 4.dp))

        SettingsToggleRow(
            label = stringResource(Res.string.settings_seasonal_label),
            detail = stringResource(Res.string.settings_seasonal_detail),
            checked = settings.seasonalTouchesEnabled,
            onCheckedChange = { scope.launch { graph.settingsRepository.setSeasonalTouchesEnabled(it) } },
        )

        if (graph.betaGamesOffered) {
            HorizontalDivider(Modifier.padding(vertical = 4.dp))

            SettingsToggleRow(
                label = stringResource(Res.string.settings_beta_games_label),
                detail = stringResource(Res.string.settings_beta_games_detail),
                checked = settings.betaGamesEnabled,
                onCheckedChange = { scope.launch { graph.settingsRepository.setBetaGamesEnabled(it) } },
            )
        }
    }
}

@Composable
private fun SettingsDropdownRow(
    label: String,
    value: String,
    expanded: Boolean,
    onClick: () -> Unit,
    detail: String? = null,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    emoji: String? = null,
    trailingIcon: ImageVector = Icons.Filled.ExpandMore,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
            when {
                icon != null -> Icon(icon, contentDescription = null, tint = iconTint ?: MaterialTheme.colorScheme.onSurfaceVariant)
                emoji != null -> Text(emoji, style = MaterialTheme.typography.titleMedium)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Icon(trailingIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private val MORE_PLAY_DEFAULT_TOGGLES = listOf(
    GameToggle.MISTAKES,
    GameToggle.REDUCE_MOTION,
    GameToggle.LEFT_HANDED,
    GameToggle.PINCH_ZOOM,
    GameToggle.CONFIRM_END,
)

@Composable
private fun SettingsSectionHeading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    detail: String? = null,
    enabled: Boolean = true,
) {
    val alpha = if (enabled) 1f else DISABLED_ALPHA
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha))
            if (detail != null) {
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

private const val DISABLED_ALPHA = 0.38f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyReminderSettings(settings: AppSettings) {
    val graph = LocalAppGraph.current
    val scope = rememberCoroutineScope()
    val permission = rememberReminderPermission(
        permissionAskedBefore = settings.dailyReminderPermissionAsked,
        onAsked = { scope.launch { graph.settingsRepository.markDailyReminderPermissionAsked() } },
        onGranted = { scope.launch { graph.settingsRepository.setDailyReminderEnabled(true) } },
    )
    var showTimePicker by remember { mutableStateOf(false) }

    val active = settings.dailyReminderEnabled && permission.granted

    SettingsToggleRow(
        label = stringResource(Res.string.settings_daily_reminder),
        detail = stringResource(Res.string.settings_daily_reminder_detail),
        checked = active,
        onCheckedChange = { turnOn ->
            if (!turnOn) {
                scope.launch { graph.settingsRepository.setDailyReminderEnabled(false) }
            } else if (permission.granted) {
                scope.launch { graph.settingsRepository.setDailyReminderEnabled(true) }
            } else {
                scope.launch { graph.settingsRepository.setDailyReminderEnabled(true) }
                permission.request()
            }
        },
    )

    val timeText = formatShortTime(settings.dailyReminderTime)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = active) { showTimePicker = true }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val alpha = if (active) 1f else 0.38f
        Text(
            stringResource(Res.string.settings_daily_reminder_time),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
        )
        Text(
            timeText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary.copy(alpha = alpha),
        )
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = settings.dailyReminderTime.hour,
            initialMinute = settings.dailyReminderTime.minute,
            is24Hour = is24HourClock(),
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showTimePicker = false
                    scope.launch { graph.settingsRepository.setDailyReminderTime(LocalTime(pickerState.hour, pickerState.minute)) }
                }) { Text(stringResource(Res.string.settings_daily_reminder_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(Res.string.common_cancel)) }
            },
            text = { TimePicker(state = pickerState) },
        )
    }
}
