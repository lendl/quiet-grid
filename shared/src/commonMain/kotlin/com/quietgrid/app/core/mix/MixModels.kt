package com.quietgrid.app.core.mix

import com.quietgrid.app.core.GameId
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

enum class MixEntryMode { PUZZLE, CHALLENGER }

@Serializable
data class MixEntry(
    val gameId: String,
    val mode: MixEntryMode,
    val difficulty: String? = null,
    val weight: Int,
)

@Serializable
data class Mix(
    val id: String,
    val name: String,
    val entries: List<MixEntry>,
)

@OptIn(ExperimentalUuidApi::class)
fun newMixId(): String = Uuid.random().toString()

inline fun nextMixName(existingNames: Collection<String>, nameForNumber: (Int) -> String): String {
    var number = existingNames.size + 1
    while (true) {
        val name = nameForNumber(number)
        if (name !in existingNames) return name
        number++
    }
}

fun groupEntriesByKnownGame(entries: List<MixEntry>): List<Pair<GameId, List<MixEntry>>> =
    entries.groupBy { it.gameId }
        .mapNotNull { (gameIdKey, groupEntries) ->
            val gameId = GameId.entries.firstOrNull { it.key == gameIdKey } ?: return@mapNotNull null
            gameId to groupEntries
        }

fun Mix.knownGameIds(): List<GameId> = groupEntriesByKnownGame(entries).map { it.first }
