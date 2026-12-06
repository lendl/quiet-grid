package com.quietgrid.app.platform

import android.content.Context
import android.os.Build

class AndroidAppInfo(context: Context) : AppInfo {
    override val versionName: String =
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull() ?: "unknown"

    override val system: String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

    override val device: String = "${Build.MANUFACTURER} ${Build.MODEL}"
}
