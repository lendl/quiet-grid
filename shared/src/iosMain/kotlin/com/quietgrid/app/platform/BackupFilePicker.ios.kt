package com.quietgrid.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer
import okio.use
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UniformTypeIdentifiers.UTTypeJSON
import platform.darwin.NSObject
import kotlin.coroutines.resume

@Composable
actual fun rememberBackupFilePicker(
    onSave: (BackupDestination) -> Unit,
    onOpen: (BackupSource) -> Unit,
): BackupFilePicker {
    val currentOnSave by rememberUpdatedState(onSave)
    val currentOnOpen by rememberUpdatedState(onOpen)
    return remember { IosBackupFilePicker({ currentOnSave(it) }, { currentOnOpen(it) }) }
}

private class IosBackupFilePicker(
    private val onSave: (BackupDestination) -> Unit,
    private val onOpen: (BackupSource) -> Unit,
) : BackupFilePicker {
    private var openDelegate: DocumentPickerDelegate? = null

    override fun save(fileName: String) = onSave(PickedBackupDestination(fileName))

    override fun open() {
        val presenter = topViewController() ?: return
        val delegate = DocumentPickerDelegate { url ->
            openDelegate = null
            if (url != null) onOpen(UrlBackupSource(url))
        }
        openDelegate = delegate
        val controller = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeJSON), asCopy = true)
        controller.delegate = delegate
        presenter.presentViewController(controller, animated = true, completion = null)
    }
}

private class PickedBackupDestination(private val fileName: String) : BackupDestination {
    private var delegate: DocumentPickerDelegate? = null

    override suspend fun write(text: String): Boolean {
        val file = "${NSTemporaryDirectory().trimEnd('/')}/$fileName".toPath()
        withContext(Dispatchers.IO) { FileSystem.SYSTEM.write(file) { writeUtf8(text) } }
        return try {
            withContext(Dispatchers.Main) { export(file) }
        } finally {
            delegate = null
            FileSystem.SYSTEM.delete(file, mustExist = false)
        }
    }

    private suspend fun export(file: Path): Boolean {
        val presenter = topViewController() ?: throw IOException("No screen to show the file picker on")
        return suspendCancellableCoroutine { continuation ->
            val pickerDelegate = DocumentPickerDelegate { url -> if (continuation.isActive) continuation.resume(url != null) }
            delegate = pickerDelegate
            val controller = UIDocumentPickerViewController(
                forExportingURLs = listOf(NSURL.fileURLWithPath(file.toString())),
                asCopy = true,
            )
            controller.delegate = pickerDelegate
            presenter.presentViewController(controller, animated = true, completion = null)
        }
    }
}

private class UrlBackupSource(private val url: NSURL) : BackupSource {
    override suspend fun fileName(): String = url.lastPathComponent.orEmpty()

    override suspend fun readText(): String? = withContext(Dispatchers.IO) {
        val path = url.path ?: throw IOException("The picked file has no path")
        FileSystem.SYSTEM.source(path.toPath()).buffer().use { it.readBackupText() }
    }
}

private class DocumentPickerDelegate(private val onResult: (NSURL?) -> Unit) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        onResult(didPickDocumentsAtURLs.firstOrNull() as? NSURL)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        onResult(null)
    }
}
