package com.quietgrid.app.platform

import androidx.compose.runtime.Composable

interface ReminderPermission {
    val granted: Boolean
    fun request()
}

@Composable
expect fun rememberReminderPermission(
    permissionAskedBefore: Boolean,
    onAsked: () -> Unit,
    onGranted: () -> Unit,
): ReminderPermission

@Composable
expect fun rememberFirstSubscribePermissionRequest(
    permissionAskedBefore: () -> Boolean,
    onAsked: () -> Unit,
): () -> Unit
