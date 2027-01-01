package com.quietgrid.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quietgrid.app.core.today
import com.quietgrid.app.data.backup.BackupProblem
import com.quietgrid.app.data.backup.BackupReadResult
import com.quietgrid.app.data.backup.BackupService
import com.quietgrid.app.data.backup.BackupSummary
import com.quietgrid.app.data.backup.QuietGridBackup
import com.quietgrid.app.platform.BackupDestination
import com.quietgrid.app.platform.BackupSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

enum class DataTask { EXPORT, READ, IMPORT, CLEAR }

enum class DataResult { SAVED, IMPORTED, CLEARED }

enum class DataFailure { NOT_A_BACKUP, TOO_NEW, EXPORT_FAILED, READ_FAILED, IMPORT_FAILED, CLEAR_FAILED }

sealed interface YourDataState {
    data object Overview : YourDataState
    data object ConfirmClear : YourDataState
    data class ConfirmImport(
        val fileName: String,
        val backup: QuietGridBackup,
        val device: BackupSummary,
        val incoming: BackupSummary,
    ) : YourDataState
    data class Working(val task: DataTask) : YourDataState
    data class Done(val result: DataResult, val languageChanged: Boolean = false) : YourDataState
    data class Failed(val reason: DataFailure) : YourDataState
}

fun backupFileName(date: LocalDate = today()): String = "quietgrid-backup-$date.json"

class YourDataViewModel(
    private val backupService: BackupService,
    private val afterDataReplaced: suspend () -> Unit,
    private val workDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private val current = MutableStateFlow<YourDataState>(YourDataState.Overview)
    val state: StateFlow<YourDataState> = current.asStateFlow()

    fun export(destination: BackupDestination) = work(DataTask.EXPORT, DataFailure.EXPORT_FAILED) {
        val saved = destination.write(backupService.export())
        if (saved) YourDataState.Done(DataResult.SAVED) else YourDataState.Overview
    }

    fun open(source: BackupSource) = work(DataTask.READ, DataFailure.READ_FAILED) {
        val text = source.readText()
        val result = text?.let { withContext(workDispatcher) { backupService.read(it) } }
        when (result) {
            null -> YourDataState.Failed(DataFailure.NOT_A_BACKUP)
            is BackupReadResult.Invalid -> YourDataState.Failed(result.reason.toFailure())
            is BackupReadResult.Valid -> YourDataState.ConfirmImport(
                fileName = source.fileName(),
                backup = result.backup,
                device = backupService.summaryOfThisPhone(),
                incoming = result.summary,
            )
        }
    }

    fun replace() {
        val confirm = current.value as? YourDataState.ConfirmImport ?: return
        work(DataTask.IMPORT, DataFailure.IMPORT_FAILED) {
            YourDataState.Done(DataResult.IMPORTED, changeData { backupService.restore(confirm.backup) })
        }
    }

    fun askToClear() {
        if (current.value == YourDataState.Overview) current.value = YourDataState.ConfirmClear
    }

    fun clear() = work(DataTask.CLEAR, DataFailure.CLEAR_FAILED) {
        YourDataState.Done(DataResult.CLEARED, changeData(backupService::clearAll))
    }

    fun close() {
        if (current.value !is YourDataState.Working) current.value = YourDataState.Overview
    }

    private suspend fun changeData(change: suspend () -> Boolean): Boolean = withContext(NonCancellable) {
        val languageChanged = change()
        try {
            afterDataReplaced()
        } catch (_: Exception) {
            return@withContext languageChanged
        }
        languageChanged
    }

    private fun work(task: DataTask, failure: DataFailure, action: suspend () -> YourDataState) {
        if (current.value is YourDataState.Working) return
        current.value = YourDataState.Working(task)
        viewModelScope.launch {
            current.value = try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                YourDataState.Failed(failure)
            }
        }
    }
}

private fun BackupProblem.toFailure(): DataFailure = when (this) {
    BackupProblem.NotABackup -> DataFailure.NOT_A_BACKUP
    BackupProblem.TooNew -> DataFailure.TOO_NEW
}
