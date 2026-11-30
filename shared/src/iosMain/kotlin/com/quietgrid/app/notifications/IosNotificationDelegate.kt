package com.quietgrid.app.notifications

import com.quietgrid.app.LaunchRequest
import com.quietgrid.shared.iosAppGraph
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

object IosNotificationDelegate : NSObject(), UNUserNotificationCenterDelegateProtocol {
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit,
    ) {
        val identifier = didReceiveNotificationResponse.notification.request.identifier
        if (isDailyReminderIdentifier(identifier)) {
            dispatch_async(dispatch_get_main_queue()) { iosAppGraph.launchRequests.value = LaunchRequest.DailyTab }
        }
        withCompletionHandler()
    }
}
