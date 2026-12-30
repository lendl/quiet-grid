package com.quietgrid.app.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import okio.IOException
import okio.buffer
import okio.source

private const val BACKUP_MIME_TYPE = "application/json"
private val OPEN_MIME_TYPES = arrayOf(BACKUP_MIME_TYPE, "text/plain", "*/*")

@Composable
actual fun rememberBackupFilePicker(
    onSave: (BackupDestination) -> Unit,
    onOpen: (BackupSource) -> Unit,
): BackupFilePicker {
    val context = LocalContext.current.applicationContext
    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(BACKUP_MIME_TYPE)) { uri ->
        if (uri != null) onSave(UriBackupDestination(context, uri))
    }
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onOpen(UriBackupSource(context, uri))
    }
    return object : BackupFilePicker {
        override fun save(fileName: String) {
            try {
                saveLauncher.launch(fileName)
            } catch (_: ActivityNotFoundException) {
                onSave(BackupDestination { throw IOException("No app can save files") })
            }
        }

        override fun open() {
            try {
                openLauncher.launch(OPEN_MIME_TYPES)
            } catch (_: ActivityNotFoundException) {
                onOpen(NoBackupSource)
            }
        }
    }
}

private object NoBackupSource : BackupSource {
    override suspend fun fileName(): String = ""
    override suspend fun readText(): String? = throw IOException("No app can open files")
}

private class UriBackupDestination(private val context: Context, private val uri: Uri) : BackupDestination {
    override suspend fun write(text: String): Boolean = withContext(NonCancellable + Dispatchers.IO) {
        val stream = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Can't write the backup")
        stream.use { it.write(text.encodeToByteArray()) }
        true
    }
}

private class UriBackupSource(private val context: Context, private val uri: Uri) : BackupSource {
    override suspend fun fileName(): String = withContext(Dispatchers.IO) {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            ?: uri.lastPathSegment.orEmpty()
    }

    override suspend fun readText(): String? = withContext(Dispatchers.IO) {
        val stream = context.contentResolver.openInputStream(uri) ?: throw IOException("Can't read the backup")
        stream.source().buffer().use { it.readBackupText() }
    }
}
