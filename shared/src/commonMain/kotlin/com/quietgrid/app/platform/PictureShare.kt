package com.quietgrid.app.platform

import androidx.compose.ui.graphics.ImageBitmap

interface PictureShare {
    suspend fun share(image: ImageBitmap, chooserTitle: String): Boolean
}
