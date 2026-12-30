package com.quietgrid.app.platform

import androidx.compose.runtime.Composable
import okio.BufferedSource

private const val MAX_BACKUP_BYTES = 32L * 1024 * 1024

fun interface BackupDestination {
    suspend fun write(text: String): Boolean
}

interface BackupSource {
    suspend fun fileName(): String
    suspend fun readText(): String?
}

interface BackupFilePicker {
    fun save(fileName: String)
    fun open()
}

@Composable
expect fun rememberBackupFilePicker(
    onSave: (BackupDestination) -> Unit,
    onOpen: (BackupSource) -> Unit,
): BackupFilePicker

internal fun BufferedSource.readBackupText(): String? = if (request(MAX_BACKUP_BYTES + 1)) null else readUtf8()
