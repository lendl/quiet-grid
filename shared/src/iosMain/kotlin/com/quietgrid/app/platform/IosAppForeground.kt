package com.quietgrid.app.platform

import com.quietgrid.app.session.AppForeground
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidEnterBackgroundNotification
import platform.UIKit.UIApplicationState
import platform.UIKit.UIApplicationWillEnterForegroundNotification
import kotlin.concurrent.Volatile

class IosAppForeground : AppForeground {
    @Volatile
    private var foreground: Boolean =
        UIApplication.sharedApplication.applicationState != UIApplicationState.UIApplicationStateBackground

    init {
        val center = NSNotificationCenter.defaultCenter
        center.addObserverForName(UIApplicationDidEnterBackgroundNotification, null, NSOperationQueue.mainQueue) {
            foreground = false
        }
        center.addObserverForName(UIApplicationWillEnterForegroundNotification, null, NSOperationQueue.mainQueue) {
            foreground = true
        }
    }

    override fun isForeground(): Boolean = foreground
}
