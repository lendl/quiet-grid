package com.quietgrid.app.games.whodidit

import com.quietgrid.engine.whodidit.WhoDidItPuzzleEntry
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

internal val whoDidItSamples: List<WhoDidItPuzzleEntry> by lazy {
    val raw = WhoDidItPuzzleEntry::class.java.classLoader!!.getResource("whodidit_sample_puzzles.json")!!.readText()
    Json { ignoreUnknownKeys = true }.decodeFromString(ListSerializer(WhoDidItPuzzleEntry.serializer()), raw)
}

internal fun whoDidItSample(difficulty: String): WhoDidItPuzzleEntry = whoDidItSamples.first { it.difficulty == difficulty }
