package com.quietgrid.app.platform

import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIDevice
import platform.UIKit.UIInterfaceOrientationMask
import platform.UIKit.UIInterfaceOrientationMaskAll
import platform.UIKit.UIInterfaceOrientationMaskAllButUpsideDown
import platform.UIKit.UIUserInterfaceIdiomPad
import platform.UIKit.UIWindowSceneGeometryPreferencesIOS
import platform.UIKit.setNeedsUpdateOfSupportedInterfaceOrientations

internal object IosOrientationLock {
    private val requests = mutableListOf<Pair<Any, UIInterfaceOrientationMask>>()

    val mask: UIInterfaceOrientationMask
        get() = requests.lastOrNull()?.second ?: defaultMask()

    fun request(requested: UIInterfaceOrientationMask): Any {
        val token = Any()
        requests.add(token to requested)
        apply()
        return token
    }

    fun release(token: Any) {
        requests.removeAll { it.first === token }
        apply()
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun apply() {
        val window = keyWindow() ?: return
        window.rootViewController?.setNeedsUpdateOfSupportedInterfaceOrientations()
        val scene = window.windowScene ?: return
        scene.requestGeometryUpdateWithPreferences(UIWindowSceneGeometryPreferencesIOS(mask), errorHandler = null)
    }

    private fun defaultMask(): UIInterfaceOrientationMask =
        if (UIDevice.currentDevice.userInterfaceIdiom == UIUserInterfaceIdiomPad) {
            UIInterfaceOrientationMaskAll
        } else {
            UIInterfaceOrientationMaskAllButUpsideDown
        }
}
