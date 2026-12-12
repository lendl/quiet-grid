package com.quietgrid.cli

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class DifficultyAuditEntry(
    val dedupeKey: String,
    val difficulty: String,
    val hardestTechnique: String?,
    val stepCount: Int,
    val score: Int,
    val generatedAt: String,
)

@Serializable
private data class GenerationStateFile(
    val triedKeys: MutableMap<String, String> = mutableMapOf(),
    val difficultyAudit: MutableList<DifficultyAuditEntry> = mutableListOf(),
    var nextPuzzleSequence: Int = 1,
)

class GenerationState(private val statePath: String) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    private val file = File(statePath)
    private val state: GenerationStateFile = if (file.exists()) {
        json.decodeFromString(GenerationStateFile.serializer(), file.readText())
    } else {
        GenerationStateFile()
    }

    @Synchronized
    fun hasTried(dedupeKey: String): Boolean = state.triedKeys.containsKey(dedupeKey)

    @Synchronized
    fun recordTried(dedupeKey: String, status: String) {
        state.triedKeys[dedupeKey] = status
    }

    @Synchronized
    fun recordDifficultyAudit(entry: DifficultyAuditEntry) {
        state.difficultyAudit.add(entry)
    }

    @Synchronized
    fun nextPuzzleId(prefix: String): String {
        val id = "$prefix-${state.nextPuzzleSequence}"
        state.nextPuzzleSequence += 1
        return id
    }

    @Synchronized
    fun save() {
        writeFileAtomically(file, json.encodeToString(GenerationStateFile.serializer(), state))
    }
}
