package com.quietgrid.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quietgrid.app.appViewModel
import com.quietgrid.app.data.backup.BackupSummary
import com.quietgrid.app.platform.DateStyle
import com.quietgrid.app.platform.PlatformBackHandler
import com.quietgrid.app.platform.configurationLocaleTag
import com.quietgrid.app.platform.formatDate
import com.quietgrid.app.platform.rememberAppRestart
import com.quietgrid.app.platform.rememberBackupFilePicker
import com.quietgrid.app.ui.components.AppTopBar
import com.quietgrid.app.ui.components.PuzzleLoadingIndicator
import com.quietgrid.shared.resources.Res
import com.quietgrid.shared.resources.backup_back
import com.quietgrid.shared.resources.backup_choose_another
import com.quietgrid.shared.resources.backup_clear_confirm
import com.quietgrid.shared.resources.backup_clear_detail
import com.quietgrid.shared.resources.backup_clear_export_first
import com.quietgrid.shared.resources.backup_clear_failed
import com.quietgrid.shared.resources.backup_clear_failed_detail
import com.quietgrid.shared.resources.backup_clear_intro
import com.quietgrid.shared.resources.backup_clear_item_badges
import com.quietgrid.shared.resources.backup_clear_item_daily
import com.quietgrid.shared.resources.backup_clear_item_favorites
import com.quietgrid.shared.resources.backup_clear_item_puzzle
import com.quietgrid.shared.resources.backup_clear_item_stats
import com.quietgrid.shared.resources.backup_clear_label
import com.quietgrid.shared.resources.backup_clear_warning
import com.quietgrid.shared.resources.backup_cleared
import com.quietgrid.shared.resources.backup_cleared_detail
import com.quietgrid.shared.resources.backup_done
import com.quietgrid.shared.resources.backup_export_detail
import com.quietgrid.shared.resources.backup_export_failed
import com.quietgrid.shared.resources.backup_export_label
import com.quietgrid.shared.resources.backup_import_badges
import com.quietgrid.shared.resources.backup_import_detail
import com.quietgrid.shared.resources.backup_import_failed
import com.quietgrid.shared.resources.backup_import_favorites
import com.quietgrid.shared.resources.backup_import_games_played
import com.quietgrid.shared.resources.backup_import_in_backup
import com.quietgrid.shared.resources.backup_import_included
import com.quietgrid.shared.resources.backup_import_journey_levels
import com.quietgrid.shared.resources.backup_import_label
import com.quietgrid.shared.resources.backup_import_made_on
import com.quietgrid.shared.resources.backup_import_mixes
import com.quietgrid.shared.resources.backup_import_no_language
import com.quietgrid.shared.resources.backup_import_replace
import com.quietgrid.shared.resources.backup_import_this_device
import com.quietgrid.shared.resources.backup_import_warning
import com.quietgrid.shared.resources.backup_imported
import com.quietgrid.shared.resources.backup_imported_detail
import com.quietgrid.shared.resources.backup_intro
import com.quietgrid.shared.resources.backup_not_a_backup
import com.quietgrid.shared.resources.backup_nothing_changed
import com.quietgrid.shared.resources.backup_read_failed
import com.quietgrid.shared.resources.backup_saved
import com.quietgrid.shared.resources.backup_saved_detail
import com.quietgrid.shared.resources.backup_section
import com.quietgrid.shared.resources.backup_too_new
import com.quietgrid.shared.resources.backup_too_new_detail
import com.quietgrid.shared.resources.backup_try_again
import com.quietgrid.shared.resources.backup_working_clear
import com.quietgrid.shared.resources.backup_working_export
import com.quietgrid.shared.resources.backup_working_import
import com.quietgrid.shared.resources.backup_working_read
import com.quietgrid.shared.resources.common_cancel
import com.quietgrid.shared.resources.common_settings
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

private const val LABEL_WEIGHT = 1.4f
private const val FADE_IN_MS = 250
private const val FADE_OUT_MS = 200

private val CLEARED_ITEMS = listOf(
    Res.string.backup_clear_item_stats,
    Res.string.backup_clear_item_badges,
    Res.string.backup_clear_item_favorites,
    Res.string.backup_clear_item_daily,
    Res.string.backup_clear_item_puzzle,
    Res.string.common_settings,
)

@Composable
fun YourDataScreen(onBack: () -> Unit, onClear: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = appViewModel { graph -> YourDataViewModel(graph.backupService, graph::afterDataReplaced) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val picker = rememberBackupFilePicker(onSave = viewModel::export, onOpen = viewModel::open)
    val restartApp = rememberAppRestart()
    val exportBackup = { picker.save(backupFileName()) }

    fun leave() {
        val done = viewModel.state.value as? YourDataState.Done
        viewModel.close()
        if (done?.result == DataResult.CLEARED) onClear()
        if (done?.languageChanged == true) restartApp()
    }

    PlatformBackHandler(enabled = state != YourDataState.Overview, onBack = ::leave)

    AnimatedContent(
        targetState = state,
        modifier = modifier.fillMaxSize(),
        label = "yourData",
        transitionSpec = { fadeIn(tween(FADE_IN_MS)) togetherWith fadeOut(tween(FADE_OUT_MS)) },
    ) { shown ->
        when (shown) {
            YourDataState.Overview -> OverviewPage(onBack, exportBackup, picker::open, viewModel::askToClear)
            YourDataState.ConfirmClear -> ConfirmClearPage(::leave, exportBackup, viewModel::clear)
            is YourDataState.ConfirmImport -> ConfirmImportPage(shown, ::leave, viewModel::replace)
            is YourDataState.Working -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PuzzleLoadingIndicator(text = stringResource(shown.task.textRes))
            }
            is YourDataState.Done -> DonePage(shown.result, ::leave)
            is YourDataState.Failed -> FailedPage(
                reason = shown.reason,
                onRetry = when (shown.reason) {
                    DataFailure.EXPORT_FAILED -> exportBackup
                    DataFailure.CLEAR_FAILED -> viewModel::clear
                    else -> picker::open
                },
                onBack = ::leave,
            )
        }
    }
}

@Composable
private fun OverviewPage(onBack: () -> Unit, onExport: () -> Unit, onImport: () -> Unit, onClear: () -> Unit) {
    DataPage(title = stringResource(Res.string.backup_section), onBack = onBack) {
        Text(
            stringResource(Res.string.backup_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp),
        )
        SupportRow(
            icon = Icons.Filled.FileDownload,
            iconTint = MaterialTheme.colorScheme.primary,
            label = stringResource(Res.string.backup_export_label),
            detail = stringResource(Res.string.backup_export_detail),
            onClick = onExport,
        )
        SupportRow(
            icon = Icons.Filled.FileUpload,
            iconTint = MaterialTheme.colorScheme.primary,
            label = stringResource(Res.string.backup_import_label),
            detail = stringResource(Res.string.backup_import_detail),
            onClick = onImport,
        )
        HorizontalDivider(Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
        SupportRow(
            icon = Icons.Filled.Delete,
            iconTint = MaterialTheme.colorScheme.error,
            label = stringResource(Res.string.backup_clear_label),
            detail = stringResource(Res.string.backup_clear_detail),
            onClick = onClear,
        )
    }
}

@Composable
private fun ConfirmClearPage(onBack: () -> Unit, onExport: () -> Unit, onClear: () -> Unit) {
    DataPage(
        title = stringResource(Res.string.backup_clear_label),
        onBack = onBack,
        buttons = {
            QuietButton(Res.string.backup_clear_export_first, onExport)
            Button(
                onClick = onClear,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) { Text(stringResource(Res.string.backup_clear_confirm)) }
        },
    ) {
        Text(stringResource(Res.string.backup_clear_intro), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 8.dp))
        CLEARED_ITEMS.forEach { item ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                Text(stringResource(item), style = MaterialTheme.typography.bodyLarge)
            }
        }
        WarningText(Res.string.backup_clear_warning)
    }
}

@Composable
private fun ConfirmImportPage(confirm: YourDataState.ConfirmImport, onBack: () -> Unit, onReplace: () -> Unit) {
    DataPage(
        title = stringResource(Res.string.backup_import_label),
        onBack = onBack,
        buttons = {
            MainButton(Res.string.backup_import_replace, onReplace)
            QuietButton(Res.string.common_cancel, onBack)
        },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(confirm.fileName, style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(Res.string.backup_import_made_on, rememberBackupDate(confirm.backup.createdAt)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SummaryTable(confirm.device, confirm.incoming)
        if (confirm.backup.language == null) {
            Text(
                stringResource(Res.string.backup_import_no_language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        WarningText(Res.string.backup_import_warning)
    }
}

@Composable
private fun DonePage(result: DataResult, onDone: () -> Unit) {
    ResultPage(
        icon = Icons.Filled.Check,
        iconTint = MaterialTheme.colorScheme.primary,
        title = result.titleRes,
        detail = result.detailRes,
    ) {
        MainButton(Res.string.backup_done, onDone)
    }
}

@Composable
private fun FailedPage(reason: DataFailure, onRetry: () -> Unit, onBack: () -> Unit) {
    ResultPage(
        icon = Icons.Filled.Warning,
        iconTint = MaterialTheme.colorScheme.error,
        title = reason.titleRes,
        detail = reason.detailRes,
    ) {
        MainButton(reason.retryRes, onRetry)
        QuietButton(Res.string.backup_back, onBack)
    }
}

@Composable
private fun ResultPage(
    icon: ImageVector,
    iconTint: Color,
    title: StringResource,
    detail: StringResource,
    buttons: @Composable ColumnScope.() -> Unit,
) {
    DataPage(centered = true, buttons = buttons) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(72.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(36.dp))
            }
            Text(
                stringResource(title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(detail),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DataPage(
    title: String? = null,
    onBack: () -> Unit = {},
    centered: Boolean = false,
    buttons: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        if (title != null) AppTopBar(title = title, onBack = onBack, windowInsets = WindowInsets(0, 0, 0, 0))
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val minHeight = maxHeight
            Box(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.widthIn(max = 560.dp).fillMaxWidth().heightIn(min = minHeight).padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (centered) Box(Modifier)
                    Column(Modifier.fillMaxWidth(), content = content)
                    if (buttons != null) {
                        Column(
                            Modifier.fillMaxWidth().padding(top = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            content = buttons,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainButton(label: StringResource, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(label)) }
}

@Composable
private fun QuietButton(label: StringResource, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(label)) }
}

@Composable
private fun WarningText(text: StringResource) {
    Row(
        Modifier.fillMaxWidth().padding(top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
        Text(stringResource(text), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun SummaryTable(device: BackupSummary, incoming: BackupSummary) {
    Column(Modifier.padding(top = 12.dp)) {
        SummaryRow("", stringResource(Res.string.backup_import_this_device), stringResource(Res.string.backup_import_in_backup))
        HorizontalDivider()
        listOf(
            Res.string.backup_import_games_played to BackupSummary::gamesPlayed,
            Res.string.backup_import_journey_levels to BackupSummary::journeyLevels,
            Res.string.backup_import_badges to BackupSummary::badges,
            Res.string.backup_import_favorites to BackupSummary::favorites,
            Res.string.backup_import_mixes to BackupSummary::mixes,
        ).forEach { (label, count) ->
            SummaryRow(stringResource(label), count(device).toString(), count(incoming).toString())
        }
        SummaryRow(stringResource(Res.string.common_settings), "", stringResource(Res.string.backup_import_included))
    }
}

@Composable
private fun SummaryRow(label: String, device: String, incoming: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            Modifier.weight(LABEL_WEIGHT),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(device, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End)
        Text(
            incoming,
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun rememberBackupDate(createdAt: Instant): String {
    val locale = configurationLocaleTag()
    return remember(createdAt, locale) {
        formatDate(createdAt.toLocalDateTime(TimeZone.currentSystemDefault()).date, DateStyle.MEDIUM, locale)
    }
}

private val DataTask.textRes: StringResource
    get() = when (this) {
        DataTask.EXPORT -> Res.string.backup_working_export
        DataTask.READ -> Res.string.backup_working_read
        DataTask.IMPORT -> Res.string.backup_working_import
        DataTask.CLEAR -> Res.string.backup_working_clear
    }

private val DataResult.titleRes: StringResource
    get() = when (this) {
        DataResult.SAVED -> Res.string.backup_saved
        DataResult.IMPORTED -> Res.string.backup_imported
        DataResult.CLEARED -> Res.string.backup_cleared
    }

private val DataResult.detailRes: StringResource
    get() = when (this) {
        DataResult.SAVED -> Res.string.backup_saved_detail
        DataResult.IMPORTED -> Res.string.backup_imported_detail
        DataResult.CLEARED -> Res.string.backup_cleared_detail
    }

private val DataFailure.titleRes: StringResource
    get() = when (this) {
        DataFailure.NOT_A_BACKUP -> Res.string.backup_not_a_backup
        DataFailure.TOO_NEW -> Res.string.backup_too_new
        DataFailure.EXPORT_FAILED -> Res.string.backup_export_failed
        DataFailure.READ_FAILED -> Res.string.backup_read_failed
        DataFailure.IMPORT_FAILED -> Res.string.backup_import_failed
        DataFailure.CLEAR_FAILED -> Res.string.backup_clear_failed
    }

private val DataFailure.detailRes: StringResource
    get() = when (this) {
        DataFailure.TOO_NEW -> Res.string.backup_too_new_detail
        DataFailure.CLEAR_FAILED -> Res.string.backup_clear_failed_detail
        else -> Res.string.backup_nothing_changed
    }

private val DataFailure.retryRes: StringResource
    get() = when (this) {
        DataFailure.EXPORT_FAILED, DataFailure.CLEAR_FAILED -> Res.string.backup_try_again
        else -> Res.string.backup_choose_another
    }
