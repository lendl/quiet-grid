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

enum class BackupMessage { SAVED, IMPORTED }

enum class BackupFailure { NOT_A_BACKUP, TOO_NEW, EXPORT_FAILED, READ_FAILED, IMPORT_FAILED }

sealed interface BackupState {
    data object Idle : BackupState
    data object Working : BackupState
    data class Confirm(
        val fileName: String,
        val backup: QuietGridBackup,
        val phone: BackupSummary,
        val incoming: BackupSummary,
        val replacing: Boolean = false,
    ) : BackupState
    data class Done(val message: BackupMessage) : BackupState
    data class Failed(val reason: BackupFailure) : BackupState
}

fun backupFileName(date: LocalDate = today()): String = "quietgrid-backup-$date.json"

class BackupViewModel(
    private val backupService: BackupService,
    private val afterRestore: suspend () -> Unit,
    private val workDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private val current = MutableStateFlow<BackupState>(BackupState.Idle)
    val state: StateFlow<BackupState> = current.asStateFlow()

    fun export(destination: BackupDestination) = work(BackupFailure.EXPORT_FAILED) {
        val saved = destination.write(backupService.export())
        if (saved) BackupState.Done(BackupMessage.SAVED) else BackupState.Idle
    }

    fun open(source: BackupSource) = work(BackupFailure.READ_FAILED) {
        val text = source.readText()
        val result = text?.let { withContext(workDispatcher) { backupService.read(it) } }
        when (result) {
            null -> BackupState.Failed(BackupFailure.NOT_A_BACKUP)
            is BackupReadResult.Invalid -> BackupState.Failed(result.reason.toFailure())
            is BackupReadResult.Valid -> BackupState.Confirm(
                fileName = source.fileName(),
                backup = result.backup,
                phone = backupService.summaryOfThisPhone(),
                incoming = result.summary,
            )
        }
    }

    fun cancelImport() {
        val confirm = current.value as? BackupState.Confirm ?: return
        if (!confirm.replacing) current.value = BackupState.Idle
    }

    fun replace() {
        val confirm = current.value as? BackupState.Confirm ?: return
        if (confirm.replacing) return
        run(confirm.copy(replacing = true), BackupFailure.IMPORT_FAILED) {
            withContext(NonCancellable) {
                backupService.restore(confirm.backup)
                afterRestore()
            }
            BackupState.Done(BackupMessage.IMPORTED)
        }
    }

    private fun work(failure: BackupFailure, action: suspend () -> BackupState) {
        if (current.value is BackupState.Working || current.value is BackupState.Confirm) return
        run(BackupState.Working, failure, action)
    }

    private fun run(during: BackupState, failure: BackupFailure, action: suspend () -> BackupState) {
        current.value = during
        viewModelScope.launch {
            current.value = try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                BackupState.Failed(failure)
            }
        }
    }
}

private fun BackupProblem.toFailure(): BackupFailure = when (this) {
    BackupProblem.NotABackup -> BackupFailure.NOT_A_BACKUP
    BackupProblem.TooNew -> BackupFailure.TOO_NEW
}
