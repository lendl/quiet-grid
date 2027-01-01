package com.quietgrid.app.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIImage
import platform.UIKit.popoverPresentationController

class IosPictureShare : PictureShare {

    override suspend fun share(image: ImageBitmap, chooserTitle: String): Boolean {
        val picture = uiImage(image) ?: return false
        return present(listOf(picture))
    }

    private suspend fun uiImage(image: ImageBitmap): UIImage? = pngData(image)?.let { UIImage(data = it) }

    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    private suspend fun pngData(image: ImageBitmap): NSData? = withContext(Dispatchers.Default) {
        val bytes = Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes ?: return@withContext null
        bytes.usePinned { pinned -> NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong()) }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun present(items: List<Any>): Boolean {
        val presenter = topViewController() ?: return false
        val controller = UIActivityViewController(activityItems = items, applicationActivities = null)
        controller.popoverPresentationController?.let { popover ->
            popover.sourceView = presenter.view
            presenter.view.bounds.useContents {
                popover.sourceRect = CGRectMake(size.width / 2, size.height / 2, 0.0, 0.0)
            }
            popover.permittedArrowDirections = 0u
        }
        presenter.presentViewController(controller, animated = true, completion = null)
        return true
    }
}
