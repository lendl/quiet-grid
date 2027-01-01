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

data class BackupSummary(
    val gamesPlayed: Int,
    val journeyLevels: Int,
    val badges: Int,
    val favorites: Int,
    val mixes: Int,
)

internal fun QuietGridBackup.summary(): BackupSummary {
    val values = preferences.filterNot { isDeviceOnlyKey(it.key) }.associate { it.key to it.value }
    return BackupSummary(
        gamesPlayed = playRecords.size,
        journeyLevels = journeyProgress.count { it.cleared },
        badges = (values[BADGES_KEY]?.nested() as? JsonObject)?.size ?: 0,
        favorites = (values[FAVORITES_KEY] as? JsonArray)?.size ?: 0,
        mixes = ((values[MIXES_KEY]?.nested() as? JsonObject)?.get("mixes") as? JsonArray)?.size ?: 0,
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
