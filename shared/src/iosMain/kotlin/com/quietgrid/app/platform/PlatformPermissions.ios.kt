package com.quietgrid.app.platform

import androidx.compose.runtime.Composable

private object GrantedReminderPermission : ReminderPermission {
    override val granted: Boolean = true
    override fun request() = Unit
}

@Composable
actual fun rememberReminderPermission(
    permissionAskedBefore: Boolean,
    onAsked: () -> Unit,
    onGranted: () -> Unit,
): ReminderPermission = GrantedReminderPermission

@Composable
actual fun rememberFirstSubscribePermissionRequest(
    permissionAskedBefore: () -> Boolean,
    onAsked: () -> Unit,
): () -> Unit = {}
