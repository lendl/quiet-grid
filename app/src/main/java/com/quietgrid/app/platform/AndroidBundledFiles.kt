package com.quietgrid.app.platform

import android.content.Context
import okio.Source
import okio.source

class AndroidBundledFiles(private val context: Context) : BundledFiles {
    override fun open(path: String): Source = context.assets.open("$SHARED_FILES$path").source()

    private companion object {
        const val SHARED_FILES = "composeResources/com.quietgrid.shared.resources/files/"
    }
}
