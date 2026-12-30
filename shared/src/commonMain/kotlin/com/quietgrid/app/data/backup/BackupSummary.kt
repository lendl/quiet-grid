package com.quietgrid.app.data.backup

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private const val FAVORITES_KEY = "favorite_game_ids"
private const val MIXES_KEY = "mixes"
private const val BADGES_KEY = "badges_earned"

private val NOT_SETTINGS_KEYS = setOf(
    FAVORITES_KEY,
    MIXES_KEY,
    "last_started_mix_id",
    "daily_subscriptions",
    "quick_start_seen_game_ids",
    "new_badge_seen_game_ids",
)
private val NOT_SETTINGS_PREFIXES = listOf("stats_", "badges_")

data class BackupSummary(
    val gamesPlayed: Int,
    val journeyLevels: Int,
    val badges: Int,
    val favorites: Int,
    val mixes: Int,
    val settings: Int,
)

internal fun QuietGridBackup.summary(): BackupSummary {
    val values = preferences.filterNot { isDeviceOnlyKey(it.key) }.associate { it.key to it.value }
    return BackupSummary(
        gamesPlayed = playRecords.size,
        journeyLevels = journeyProgress.count { it.cleared },
        badges = (values[BADGES_KEY]?.nested() as? JsonObject)?.size ?: 0,
        favorites = (values[FAVORITES_KEY] as? JsonArray)?.size ?: 0,
        mixes = ((values[MIXES_KEY]?.nested() as? JsonObject)?.get("mixes") as? JsonArray)?.size ?: 0,
        settings = values.keys.count { key -> key !in NOT_SETTINGS_KEYS && NOT_SETTINGS_PREFIXES.none(key::startsWith) },
    )
}

private fun JsonElement.nested(): JsonElement? {
    val text = (this as? JsonPrimitive)?.content ?: return null
    return try {
        Json.parseToJsonElement(text)
    } catch (_: SerializationException) {
        null
    }
}
