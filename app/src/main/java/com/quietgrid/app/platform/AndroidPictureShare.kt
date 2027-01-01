package com.quietgrid.app.platform

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

private const val PNG_QUALITY = 100
private const val PICTURE_DIR = "shared_pictures"
private const val PICTURE_FILE = "quiet-grid-year.png"

class AndroidPictureShare(private val context: Context) : PictureShare {

    private val authority = "${context.packageName}.pictures"

    override suspend fun share(image: ImageBitmap, chooserTitle: String): Boolean {
        val uri = cachedPicture(image) ?: return false
        return openChooser(sendIntent(uri), chooserTitle)
    }

    private fun sendIntent(uri: Uri): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(null, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    private fun openChooser(send: Intent, chooserTitle: String): Boolean = try {
        context.startActivity(Intent.createChooser(send, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }

    private suspend fun cachedPicture(image: ImageBitmap): Uri? = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.cacheDir, PICTURE_DIR).apply { mkdirs() }
            val file = File(dir, PICTURE_FILE)
            file.outputStream().use { image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
            FileProvider.getUriForFile(context, authority, file)
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
