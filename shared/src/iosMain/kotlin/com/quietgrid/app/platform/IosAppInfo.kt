package com.quietgrid.app.platform

import platform.Foundation.NSBundle
import platform.UIKit.UIDevice

private const val SHORT_VERSION_KEY = "CFBundleShortVersionString"

class IosAppInfo : AppInfo {
    override val versionName: String =
        NSBundle.mainBundle.objectForInfoDictionaryKey(SHORT_VERSION_KEY) as? String ?: "unknown"

    override val system: String
        get() = UIDevice.currentDevice.let { "${it.systemName} ${it.systemVersion}" }

    override val device: String
        get() = UIDevice.currentDevice.model
}
