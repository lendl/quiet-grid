package com.quietgrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.Difficulty
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameCategory
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.GameMeta
import com.quietgrid.app.core.difficultyColor
import com.quietgrid.app.core.mix.Mix
import com.quietgrid.app.core.mix.MixEntry
import com.quietgrid.app.core.mix.MixEntryMode
import com.quietgrid.app.core.mix.MixEntryOption
import com.quietgrid.app.core.mix.allModeOptionsFor
import com.quietgrid.app.core.mix.entrySharePercent
import com.quietgrid.app.core.mix.gameSharePercent
import com.quietgrid.app.core.mix.groupEntriesByKnownGame
import com.quietgrid.app.core.mix.stepEntryWeight
import com.quietgrid.app.data.AppSettings
import com.quietgrid.app.data.MixRepository
import com.quietgrid.app.data.SettingsRepository
import com.quietgrid.app.games.gameDifficultyLabelRes
import com.quietgrid.app.ui.components.GameIcon
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_all
import com.quietgrid.shared.resources.common_cancel
import com.quietgrid.shared.resources.mix_delete_confirm_body
import com.quietgrid.shared.resources.mix_delete_confirm_button
import com.quietgrid.shared.resources.mix_delete_confirm_title
import com.quietgrid.shared.resources.mix_entry_challenger_chip
import com.quietgrid.shared.resources.mix_entry_decrease_content_description
import com.quietgrid.shared.resources.mix_entry_increase_content_description
import com.quietgrid.shared.resources.mix_game_share_of_mix
import com.quietgrid.shared.resources.mix_in_this_mix
import com.quietgrid.shared.resources.mix_name_label
import com.quietgrid.shared.resources.mix_pick_games_hint
import com.quietgrid.shared.resources.mix_remove_game
import com.quietgrid.shared.resources.mix_share_percent
import com.quietgrid.shared.resources.mix_sheet_hint
import com.quietgrid.shared.resources.mix_sheet_not_in_mix
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

const val MIX_NAME_FIELD_TEST_TAG = "mix_name_field"

fun mixOptionSwitchTestTag(option: MixEntryOption): String = "mix_option_${option.mode}_${option.difficulty}"
private const val MAX_MIX_ENTRY_WEIGHT = 10
private val MIX_EDITOR_MAX_WIDTH = 640.dp
private val SUMMARY_ICON_SIZE = 52.dp
private val SUMMARY_TILE_WIDTH = 76.dp
private val SHEET_ICON_SIZE = 56.dp
private val CHECK_BADGE_SIZE = 24.dp
private val GRID_MAX_ICON_SIZE = 80.dp
private val CHECK_BADGE_OVERHANG = 6.dp

@Composable
fun MixEditorScreen(mixId: String, onDone: () -> Unit, renameTrigger: Int = 0, deleteTrigger: Int = 0) {
    val graph = LocalAppGraph.current
    val cleanup = appViewModel { EmptyMixCleanupViewModel(mixId, graph.mixRepository) }
    MixEditorContent(
        mixId = mixId,
        onDone = onDone,
        settingsRepository = graph.settingsRepository,
        mixRepository = graph.mixRepository,
        saveScope = cleanup.viewModelScope,
        renameTrigger = renameTrigger,
        deleteTrigger = deleteTrigger,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MixEditorContent(
    mixId: String,
    onDone: () -> Unit,
    settingsRepository: SettingsRepository,
    mixRepository: MixRepository,
    saveScope: CoroutineScope,
    renameTrigger: Int = 0,
    deleteTrigger: Int = 0,
) {
    val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val mixes by mixRepository.mixes.collectAsStateWithLifecycle(initialValue = emptyList())
    val existing = remember(mixId, mixes) { mixes.firstOrNull { it.id == mixId } }
    val coroutineScope = rememberCoroutineScope()

    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var entries by remember(existing?.id) {
        mutableStateOf(
            (existing?.entries ?: emptyList())
                .distinctBy { Triple(it.gameId, it.mode, it.difficulty) }
                .map { it.copy(weight = it.weight.coerceIn(1, MAX_MIX_ENTRY_WEIGHT)) },
        )
    }
    var isEditingName by remember(existing?.id) { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var openGameKey by rememberSaveable(existing?.id) { mutableStateOf<String?>(null) }
    var selectedCategory by rememberSaveable { mutableStateOf<GameCategory?>(null) }

    LaunchedEffect(renameTrigger, existing?.id) {
        if (existing != null && renameTrigger > 0) isEditingName = true
    }
    LaunchedEffect(deleteTrigger, existing?.id) {
        if (existing != null && deleteTrigger > 0) showDeleteConfirm = true
    }

    fun persist(newName: String = name, newEntries: List<MixEntry> = entries) {
        saveScope.launch {
            mixRepository.saveMix(Mix(id = mixId, name = newName, entries = newEntries))
        }
    }

    fun updateEntries(newEntries: List<MixEntry>) {
        entries = newEntries
        persist(newEntries = newEntries)
    }

    fun setOption(gameId: GameId, option: MixEntryOption, include: Boolean) {
        val matches = { entry: MixEntry -> entry.gameId == gameId.key && entry.mode == option.mode && entry.difficulty == option.difficulty }
        val present = entries.any(matches)
        when {
            include && !present -> updateEntries(
                entries + MixEntry(gameId = gameId.key, mode = option.mode, difficulty = option.difficulty, weight = 1),
            )
            !include && present -> updateEntries(entries.filterNot(matches))
        }
    }

    fun stepWeight(entry: MixEntry, delta: Int) {
        if (entry.weight + delta < 1) return
        updateEntries(stepEntryWeight(entries, entry, delta))
    }

    fun removeGame(gameId: GameId) {
        updateEntries(entries.filterNot { it.gameId == gameId.key })
        openGameKey = null
    }

    fun commitRename() {
        if (!isEditingName) return
        isEditingName = false
        val resolvedName = name.ifBlank { existing?.name.orEmpty() }
        name = resolvedName
        persist(newName = resolvedName)
    }

    if (existing == null) return

    val groupedEntries = remember(entries) { groupEntriesByKnownGame(entries) }
    val gameIdsInMix = remember(groupedEntries) { groupedEntries.map { it.first }.toSet() }
    val titles = GameCatalog.games.associate { it.id to stringResource(it.titleRes) }
    val pickableGames = gamesInGridOrder(
        GameCatalog.games.filter { (!it.beta || settings.betaGamesEnabled) && (selectedCategory == null || selectedCategory in it.categories) },
        titles,
        settings.favoriteGameIds,
    )

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = MIX_EDITOR_MAX_WIDTH).fillMaxWidth()) {
            if (isEditingName) {
                MixNameEditField(
                    name = name,
                    onNameChange = { name = it },
                    onCommit = ::commitRename,
                )
                Spacer(Modifier.height(16.dp))
            }

            if (groupedEntries.isEmpty()) {
                Text(
                    stringResource(Res.string.mix_pick_games_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                MixSummaryCard(
                    groupedEntries = groupedEntries,
                    allEntries = entries,
                    onOpenGame = { openGameKey = it.key },
                )
            }

            CategoryChips(
                selected = selectedCategory,
                onSelect = { selectedCategory = it },
                modifier = Modifier.padding(top = 16.dp),
            )

            MixGameGrid(
                games = pickableGames,
                gameIdsInMix = gameIdsInMix,
                onOpenGame = { openGameKey = it.key },
                modifier = Modifier.padding(top = 14.dp),
            )
        }
    }

    val openGameId = GameId.entries.firstOrNull { it.key == openGameKey }
    if (openGameId != null) {
        ModalBottomSheet(
            onDismissRequest = { openGameKey = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            MixGameSheet(
                gameId = openGameId,
                allEntries = entries,
                onSetOption = { option, include -> setOption(openGameId, option, include) },
                onStepWeight = ::stepWeight,
                onRemoveGame = { removeGame(openGameId) },
            )
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(Res.string.mix_delete_confirm_title)) },
            text = { Text(stringResource(Res.string.mix_delete_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    coroutineScope.launch {
                        mixRepository.deleteMix(mixId)
                        onDone()
                    }
                }) { Text(stringResource(Res.string.mix_delete_confirm_button), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(stringResource(Res.string.common_cancel)) }
            },
        )
    }
}

@Composable
private fun MixNameEditField(
    name: String,
    onNameChange: (String) -> Unit,
    onCommit: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    var hasBeenFocused by remember { mutableStateOf(false) }
    var fieldValue by remember { mutableStateOf(TextFieldValue(name, selection = TextRange(0, name.length))) }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    OutlinedTextField(
        value = fieldValue,
        onValueChange = { newValue ->
            fieldValue = newValue
            onNameChange(newValue.text)
        },
        label = { Text(stringResource(Res.string.mix_name_label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onCommit() }),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(MIX_NAME_FIELD_TEST_TAG)
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    hasBeenFocused = true
                } else if (hasBeenFocused) {
                    onCommit()
                }
            },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MixSummaryCard(
    groupedEntries: List<Pair<GameId, List<MixEntry>>>,
    allEntries: List<MixEntry>,
    onOpenGame: (GameId) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp),
    ) {
        Text(
            stringResource(Res.string.mix_in_this_mix),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            groupedEntries.forEach { (gameId, _) ->
                Column(
                    Modifier
                        .width(SUMMARY_TILE_WIDTH)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) { onOpenGame(gameId) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GameIcon(gameId, size = SUMMARY_ICON_SIZE)
                    Text(
                        stringResource(GameCatalog.get(gameId).titleRes),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Text(
                        stringResource(Res.string.mix_share_percent, gameSharePercent(gameId.key, allEntries)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        MixShareBar(allEntries, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun CategoryChips(selected: GameCategory?, onSelect: (GameCategory?) -> Unit, modifier: Modifier = Modifier) {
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
private fun MixGameGrid(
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
private fun MixGameSheet(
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
