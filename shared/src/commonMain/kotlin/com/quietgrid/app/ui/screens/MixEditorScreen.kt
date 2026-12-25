package com.quietgrid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.LocalAppGraph
import com.quietgrid.app.appViewModel
import com.quietgrid.app.core.GameCatalog
import com.quietgrid.app.core.GameCategory
import com.quietgrid.app.core.GameId
import com.quietgrid.app.core.mix.Mix
import com.quietgrid.app.core.mix.MixEntry
import com.quietgrid.app.core.mix.MixEntryOption
import com.quietgrid.app.core.mix.gameSharePercent
import com.quietgrid.app.core.mix.groupEntriesByKnownGame
import com.quietgrid.app.core.mix.stepEntryWeight
import com.quietgrid.app.data.AppSettings
import com.quietgrid.app.data.MixRepository
import com.quietgrid.app.data.SettingsRepository
import com.quietgrid.app.ui.components.GameIcon
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.common_cancel
import com.quietgrid.shared.resources.mix_delete_confirm_body
import com.quietgrid.shared.resources.mix_delete_confirm_button
import com.quietgrid.shared.resources.mix_delete_confirm_title
import com.quietgrid.shared.resources.mix_in_this_mix
import com.quietgrid.shared.resources.mix_name_label
import com.quietgrid.shared.resources.mix_pick_games_hint
import com.quietgrid.shared.resources.mix_share_percent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

const val MIX_NAME_FIELD_TEST_TAG = "mix_name_field"

fun mixOptionSwitchTestTag(option: MixEntryOption): String = "mix_option_${option.mode}_${option.difficulty}"
internal const val MAX_MIX_ENTRY_WEIGHT = 10
private val MIX_EDITOR_MAX_WIDTH = 640.dp
private val SUMMARY_ICON_SIZE = 52.dp
private val SUMMARY_TILE_WIDTH = 76.dp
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
