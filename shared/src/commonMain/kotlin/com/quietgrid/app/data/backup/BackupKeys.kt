package com.quietgrid.app.data.backup

private const val DEVICE_ONLY_PREFIX = "tip_"

val DEVICE_ONLY_KEYS: Set<String> = setOf(
    "active_session",
    "active_mix_id",
    "play_history",
    "badges_queue",
    "badges_announce",
    REMINDER_PERMISSION_ASKED_KEY,
    "review_ask_play_seconds",
    "review_ask_shown",
)

const val REMINDER_PERMISSION_ASKED_KEY = "daily_reminder_permission_asked"

fun isDeviceOnlyKey(name: String): Boolean = name in DEVICE_ONLY_KEYS || name.startsWith(DEVICE_ONLY_PREFIX)
