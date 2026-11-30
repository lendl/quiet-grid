package com.quietgrid.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenNotificationSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private fun loadAuthorizationStatus(onStatus: (Long) -> Unit) {
    UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
        val status = settings?.authorizationStatus ?: UNAuthorizationStatusNotDetermined
        dispatch_async(dispatch_get_main_queue()) { onStatus(status) }
    }
}

private fun isGranted(status: Long?): Boolean =
    status == UNAuthorizationStatusAuthorized || status == UNAuthorizationStatusProvisional || status == UNAuthorizationStatusEphemeral

private fun requestAuthorization(onGranted: () -> Unit) {
    UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
        UNAuthorizationOptionAlert or UNAuthorizationOptionSound,
    ) { granted, _ ->
        if (granted) dispatch_async(dispatch_get_main_queue()) { onGranted() }
    }
}

private fun openNotificationSettings() {
    val url = NSURL.URLWithString(UIApplicationOpenNotificationSettingsURLString) ?: return
    UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any?>(), null)
}

@Composable
private fun rememberAuthorizationStatus(): MutableState<Long?> {
    val lifecycleOwner = LocalLifecycleOwner.current
    val status = remember { mutableStateOf<Long?>(null) }
    DisposableEffect(lifecycleOwner) {
        loadAuthorizationStatus { status.value = it }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) loadAuthorizationStatus { status.value = it }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return status
}

@Composable
actual fun rememberReminderPermission(
    permissionAskedBefore: Boolean,
    onAsked: () -> Unit,
    onGranted: () -> Unit,
): ReminderPermission {
    val status = rememberAuthorizationStatus()
    return object : ReminderPermission {
        override val granted: Boolean
            get() = isGranted(status.value)

        override fun request() {
            if (status.value == UNAuthorizationStatusNotDetermined) {
                onAsked()
                requestAuthorization {
                    loadAuthorizationStatus { status.value = it }
                    onGranted()
                }
            } else {
                openNotificationSettings()
            }
        }
    }
}

@Composable
actual fun rememberFirstSubscribePermissionRequest(
    permissionAskedBefore: () -> Boolean,
    onAsked: () -> Unit,
): () -> Unit = {
    if (!permissionAskedBefore()) {
        loadAuthorizationStatus { status ->
            if (status == UNAuthorizationStatusNotDetermined) {
                onAsked()
                requestAuthorization {}
            }
        }
    }
}
