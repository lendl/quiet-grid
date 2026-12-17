package com.quietgrid.app.games.cryptarithm

import com.quietgrid.engine.cryptarithm.CryptarithmPuzzle
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.toPuzzle
import kotlinx.serialization.Serializable

enum class CryptarithmStatus { PLAYING, SOLVED }

data class CryptarithmSnapshot(val digits: Map<Char, Int>, val notes: Map<Char, Set<Int>>)

data class CryptarithmSession(
    val entry: CryptarithmPuzzleEntry,
    val digits: Map<Char, Int>,
    val notes: Map<Char, Set<Int>>,
    val selected: Char?,
    val noteMode: Boolean,
    val undo: List<CryptarithmSnapshot>,
    val mistakes: Int,
    val hintsUsed: Int,
    val hintMemory: Map<Char, Set<Int>>,
    val placedOrder: List<Char>,
    val status: CryptarithmStatus,
) {
    val puzzle: CryptarithmPuzzle = entry.toPuzzle()
}

@Serializable
data class CryptarithmPersistedSnapshot(
    val digits: Map<String, Int>,
    val notes: Map<String, List<Int>>,
)

@Serializable
data class CryptarithmPersistedSession(
    val entry: CryptarithmPuzzleEntry,
    val digits: Map<String, Int>,
    val notes: Map<String, List<Int>>,
    val undo: List<CryptarithmPersistedSnapshot>,
    val mistakes: Int,
    val hintsUsed: Int,
    val hintMemory: Map<String, List<Int>>,
    val placedOrder: List<String>,
    val status: String,
)

fun createCryptarithmSession(entry: CryptarithmPuzzleEntry): CryptarithmSession {
    val puzzle = entry.toPuzzle()
    return CryptarithmSession(
        entry = entry,
        digits = puzzle.givens,
        notes = emptyMap(),
        selected = puzzle.letters.firstOrNull { it !in puzzle.givens },
        noteMode = false,
        undo = emptyList(),
        mistakes = 0,
        hintsUsed = 0,
        hintMemory = emptyMap(),
        placedOrder = emptyList(),
        status = CryptarithmStatus.PLAYING,
    )
}

fun CryptarithmSession.toPersisted(): CryptarithmPersistedSession = CryptarithmPersistedSession(
    entry = entry,
    digits = digits.toStringKeys(),
    notes = notes.toStringLists(),
    undo = undo.map { CryptarithmPersistedSnapshot(it.digits.toStringKeys(), it.notes.toStringLists()) },
    mistakes = mistakes,
    hintsUsed = hintsUsed,
    hintMemory = hintMemory.toStringLists(),
    placedOrder = placedOrder.map { it.toString() },
    status = status.name,
)

fun CryptarithmPersistedSession.toSession(): CryptarithmSession {
    val fresh = createCryptarithmSession(entry)
    val restoredDigits = fresh.digits + digits.toCharKeys()
    return fresh.copy(
        digits = restoredDigits,
        notes = notes.toCharSets(),
        selected = fresh.puzzle.letters.firstOrNull { it !in restoredDigits } ?: fresh.selected,
        undo = undo.map { CryptarithmSnapshot(fresh.digits + it.digits.toCharKeys(), it.notes.toCharSets()) },
        mistakes = mistakes,
        hintsUsed = hintsUsed,
        hintMemory = hintMemory.toCharSets(),
        placedOrder = placedOrder.mapNotNull { it.singleOrNull() },
        status = CryptarithmStatus.entries.firstOrNull { it.name == status } ?: CryptarithmStatus.PLAYING,
    )
}

private fun Map<Char, Int>.toStringKeys(): Map<String, Int> = entries.associate { it.key.toString() to it.value }

private fun Map<String, Int>.toCharKeys(): Map<Char, Int> =
    entries.mapNotNull { entry -> entry.key.singleOrNull()?.let { it to entry.value } }.toMap()

private fun Map<Char, Set<Int>>.toStringLists(): Map<String, List<Int>> =
    entries.associate { it.key.toString() to it.value.sorted() }

private fun Map<String, List<Int>>.toCharSets(): Map<Char, Set<Int>> =
    entries.mapNotNull { entry -> entry.key.singleOrNull()?.let { it to entry.value.toSet() } }.toMap()
