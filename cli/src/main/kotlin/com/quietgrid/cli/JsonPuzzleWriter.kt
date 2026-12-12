// cli/src/main/kotlin/com/quietgrid/cli/JsonPuzzleWriter.kt
package com.quietgrid.cli

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.builtins.ListSerializer
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

private val json = Json { ignoreUnknownKeys = true }

fun <T> readPuzzleEntries(path: String, serializer: KSerializer<T>): List<T> {
    val file = File(path)
    return if (file.exists()) json.decodeFromString(ListSerializer(serializer), file.readText()) else emptyList()
}

fun <T> appendPuzzleEntries(path: String, newEntries: List<T>, serializer: KSerializer<T>, dedupeKey: (T) -> String) {
    val existing = readPuzzleEntries(path, serializer)

    val existingKeys = existing.map(dedupeKey).toSet()
    val merged = existing + newEntries.filter { dedupeKey(it) !in existingKeys }

    writePuzzleEntries(path, merged, serializer)
}

fun <T> writePuzzleEntries(path: String, entries: List<T>, serializer: KSerializer<T>) {
    writeFileAtomically(File(path), json.encodeToString(ListSerializer(serializer), entries))
}

internal fun writeFileAtomically(file: File, text: String) {
    val target = file.absoluteFile
    target.parentFile?.mkdirs()
    val temp = File(target.parentFile, ".${target.name}.tmp")
    temp.writeText(text)
    Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
}
