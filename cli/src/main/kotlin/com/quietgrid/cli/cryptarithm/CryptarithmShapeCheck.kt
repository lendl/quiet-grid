package com.quietgrid.cli.cryptarithm

import com.quietgrid.engine.core.Difficulty
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_GRID
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LAYOUT_LINES
import com.quietgrid.engine.cryptarithm.CRYPTARITHM_LETTERS
import com.quietgrid.engine.cryptarithm.CryptarithmExpression
import com.quietgrid.engine.cryptarithm.CryptarithmPuzzleEntry
import com.quietgrid.engine.cryptarithm.equations
import com.quietgrid.engine.cryptarithm.hasRoot
import com.quietgrid.engine.cryptarithm.isWordSum
import com.quietgrid.engine.cryptarithm.operators
import com.quietgrid.engine.cryptarithm.words

private fun usesBrackets(text: String): Boolean = text.replace("sqrt(", "").contains('(')

private val bundledWordList: CryptarithmWordList by lazy { CryptarithmWordList.load() }

private fun wordSumProblems(entry: CryptarithmPuzzleEntry, difficulty: Difficulty, wordList: CryptarithmWordList): List<String> {
    val shape = cryptarithmWordSumShape(difficulty)
    val problems = mutableListOf<String>()
    val words = cryptarithmWordSumWords(entry)
    val used = words.flatMapTo(HashSet()) { it.toList() }
    if (entry.solution.keys.map { it.single() }.toSet() != used) problems += "solution letters differ from the board"
    if (entry.solution.size !in shape.letters) problems += "${entry.solution.size} letters, want ${shape.letters}"
    if (entry.givens.size > shape.maxGivens) problems += "${entry.givens.size} givens, want at most ${shape.maxGivens}"
    if (entry.givens.any { (letter, digit) -> entry.solution[letter] != digit }) problems += "a given differs from the solution"
    if (words.size != 3) problems += "a word sum has two words above the line and one below"
    if (words.lastOrNull()?.length !in shape.resultLength) problems += "result length outside ${shape.resultLength}"
    words.filter { it !in wordList.set }.forEach { problems += "$it is not in the word list" }
    return problems
}

fun cryptarithmShapeProblems(entry: CryptarithmPuzzleEntry, wordList: () -> CryptarithmWordList = { bundledWordList }): List<String> {
    val difficulty = Difficulty.entries.firstOrNull { it.key == entry.difficulty } ?: return listOf("unknown tier ${entry.difficulty}")
    if (entry.isWordSum) return wordSumProblems(entry, difficulty, wordList())
    if (entry.layout != CRYPTARITHM_LAYOUT_LINES && entry.layout != CRYPTARITHM_LAYOUT_GRID) return listOf("unknown layout ${entry.layout}")
    val shape = cryptarithmTierShape(difficulty, entry.layout)
    val problems = mutableListOf<String>()
    val equations = entry.equations()
    val used = equations.flatMapTo(HashSet()) { it.letters.toList() }
    if (entry.solution.keys.any { it.length != 1 || it[0] !in CRYPTARITHM_LETTERS }) problems += "letter outside the consonant set"
    if (entry.solution.keys.map { it[0] }.toSet() != used) problems += "solution letters differ from the board"
    if (entry.solution.size !in shape.letters) problems += "${entry.solution.size} letters, want ${shape.letters}"
    if (entry.givens.size != shape.givens) problems += "${entry.givens.size} givens, want ${shape.givens}"
    if (entry.givens.any { (letter, digit) -> entry.solution[letter] != digit }) problems += "a given differs from the solution"
    if (entry.layout == CRYPTARITHM_LAYOUT_LINES && entry.lines.size !in shape.lines) problems += "${entry.lines.size} lines, want ${shape.lines}"
    if (entry.layout == CRYPTARITHM_LAYOUT_GRID && (shape.gridSize == null || entry.grid.size != 2 * shape.gridSize + 1)) {
        problems += "grid of ${entry.grid.size} rows does not fit the tier"
    }
    val sides = equations.flatMap { listOf(it.left, it.right) }
    if (sides.flatMap { it.words }.any { it.length > shape.maxWordLength }) problems += "a word longer than ${shape.maxWordLength}"
    if (difficulty == Difficulty.EASY && sides.any { it !is CryptarithmExpression.Word && it.words.any { word -> word.length > 1 } }) {
        problems += "an easy operand longer than one letter"
    }
    if (sides.flatMap { it.operators }.any { it !in shape.operators }) problems += "an operator outside the tier"
    if (!shape.roots && sides.any { it.hasRoot }) problems += "a root outside the tier"
    if (!shape.brackets && entry.lines.any(::usesBrackets)) problems += "brackets outside the tier"
    return problems
}
