package com.quietgrid.app.games.cryptarithm

import com.quietgrid.app.core.Difficulty
import com.quietgrid.engine.cryptarithm.CryptarithmHint
import com.quietgrid.engine.cryptarithm.CryptarithmLineStatus
import com.quietgrid.engine.cryptarithm.cryptarithmLineStatus
import com.quietgrid.engine.cryptarithm.isCryptarithmSolved

private const val CRYPTARITHM_BASE_SCORE = 10_000
private const val CRYPTARITHM_HINT_PENALTY = 1_000
private const val CRYPTARITHM_MISTAKE_PENALTY = 1_000

private fun cryptarithmPointsPerSecond(difficulty: Difficulty): Int = when (difficulty) {
    Difficulty.EASY -> 10
    Difficulty.MEDIUM -> 5
    Difficulty.HARD -> 4
    Difficulty.EXPERT -> 3
}

fun cryptarithmScore(difficulty: Difficulty, hintsUsed: Int, mistakes: Int, elapsedSeconds: Int): Int =
    maxOf(
        0,
        CRYPTARITHM_BASE_SCORE -
            hintsUsed * CRYPTARITHM_HINT_PENALTY -
            mistakes * CRYPTARITHM_MISTAKE_PENALTY -
            elapsedSeconds * cryptarithmPointsPerSecond(difficulty),
    )

data class CryptarithmMove(
    val session: CryptarithmSession,
    val emptied: Char?,
    val checkedLines: List<Pair<Int, CryptarithmLineStatus>>,
)

private fun CryptarithmSession.isGiven(letter: Char): Boolean = letter in puzzle.givens

private fun CryptarithmSession.snapshot(): CryptarithmSnapshot = CryptarithmSnapshot(digits, notes)

private fun CryptarithmSession.editableSelection(): Char? =
    selected?.takeIf { status == CryptarithmStatus.PLAYING && it in puzzle.letters && !isGiven(it) }

fun selectCryptarithmLetter(session: CryptarithmSession, letter: Char): CryptarithmSession =
    if (letter in session.puzzle.letters && !session.isGiven(letter)) session.copy(selected = letter) else session

fun cryptarithmDigitHolder(session: CryptarithmSession, digit: Int): Char? =
    session.digits.entries.firstOrNull { it.value == digit }?.key

fun isCryptarithmDigitLocked(session: CryptarithmSession, digit: Int): Boolean =
    cryptarithmDigitHolder(session, digit)?.let { session.isGiven(it) } == true

fun isCryptarithmZeroAllowed(session: CryptarithmSession): Boolean =
    session.selected?.let { it !in session.puzzle.leadingLetters } ?: false

fun cryptarithmFilledCount(session: CryptarithmSession): Int = session.puzzle.letters.count { it in session.digits }

fun isCryptarithmBoardFull(session: CryptarithmSession): Boolean = session.puzzle.letters.all { it in session.digits }

fun placeCryptarithmDigit(session: CryptarithmSession, digit: Int, checkLines: Boolean): CryptarithmMove {
    val unchanged = CryptarithmMove(session, emptied = null, checkedLines = emptyList())
    val letter = session.editableSelection() ?: return unchanged
    val blocked = digit !in 0..9 ||
        session.digits[letter] == digit ||
        isCryptarithmDigitLocked(session, digit) ||
        (digit == 0 && letter in session.puzzle.leadingLetters)
    if (blocked) return unchanged
    val emptied = cryptarithmDigitHolder(session, digit)
    val digits = session.digits - setOfNotNull(emptied) + (letter to digit)
    val notes = (session.notes - letter)
        .mapValues { it.value - digit }
        .filterValues { it.isNotEmpty() }
    val checked = if (checkLines) checkedCryptarithmLines(session, digits, setOfNotNull(letter, emptied)) else emptyList()
    val solved = isCryptarithmSolved(session.puzzle, digits)
    val moved = session.copy(
        digits = digits,
        notes = notes,
        undo = session.undo + session.snapshot(),
        mistakes = session.mistakes + checked.count { it.second == CryptarithmLineStatus.FALSE },
        hintMemory = emptyMap(),
        placedOrder = listOf(letter) + (session.placedOrder - setOfNotNull(letter, emptied)),
        status = if (solved) CryptarithmStatus.SOLVED else CryptarithmStatus.PLAYING,
    )
    return CryptarithmMove(moved, emptied, checked)
}

private fun checkedCryptarithmLines(
    session: CryptarithmSession,
    digits: Map<Char, Int>,
    changed: Set<Char>,
): List<Pair<Int, CryptarithmLineStatus>> =
    session.puzzle.equations.withIndex().mapNotNull { (index, equation) ->
        val after = cryptarithmLineStatus(equation, digits)
        if (after == CryptarithmLineStatus.OPEN) return@mapNotNull null
        val wasOpen = cryptarithmLineStatus(equation, session.digits) == CryptarithmLineStatus.OPEN
        val touched = equation.letters.any { it in changed }
        if (wasOpen || touched) index to after else null
    }

fun toggleCryptarithmNote(session: CryptarithmSession, digit: Int): CryptarithmSession {
    val letter = session.editableSelection() ?: return session
    val blocked = digit !in 0..9 ||
        letter in session.digits ||
        isCryptarithmDigitLocked(session, digit) ||
        (digit == 0 && letter in session.puzzle.leadingLetters)
    if (blocked) return session
    val current = session.notes[letter].orEmpty()
    val next = if (digit in current) current - digit else current + digit
    return session.copy(
        notes = if (next.isEmpty()) session.notes - letter else session.notes + (letter to next),
        undo = session.undo + session.snapshot(),
    )
}

fun clearCryptarithmLetter(session: CryptarithmSession): CryptarithmSession {
    val letter = session.editableSelection() ?: return session
    return when {
        letter in session.digits -> session.copy(
            digits = session.digits - letter,
            undo = session.undo + session.snapshot(),
            hintMemory = emptyMap(),
            placedOrder = session.placedOrder - letter,
        )
        session.notes[letter].orEmpty().isNotEmpty() -> session.copy(
            notes = session.notes - letter,
            undo = session.undo + session.snapshot(),
        )
        else -> session
    }
}

fun toggleCryptarithmNoteMode(session: CryptarithmSession): CryptarithmSession = session.copy(noteMode = !session.noteMode)

fun useCryptarithmHint(session: CryptarithmSession, hint: CryptarithmHint): CryptarithmSession {
    val step = (hint as? CryptarithmHint.Step)?.step
    val eliminations = step?.removed?.takeIf { step.fixed.isEmpty() }.orEmpty()
    val memory = eliminations.entries.fold(session.hintMemory) { memory, (letter, digits) ->
        memory + (letter to memory[letter].orEmpty() + digits)
    }
    return session.copy(hintsUsed = session.hintsUsed + 1, hintMemory = memory)
}

fun undoCryptarithm(session: CryptarithmSession): CryptarithmSession {
    if (session.status != CryptarithmStatus.PLAYING) return session
    val last = session.undo.lastOrNull() ?: return session
    return session.copy(
        digits = last.digits,
        notes = last.notes,
        undo = session.undo.dropLast(1),
        hintMemory = emptyMap(),
        placedOrder = session.placedOrder.filter { it in last.digits },
    )
}
