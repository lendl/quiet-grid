package com.quietgrid.engine.cryptarithm

import kotlinx.serialization.Serializable

const val CRYPTARITHM_LETTERS = "CDFHJKLMNPRTVWY"
const val CRYPTARITHM_MAX_EXPONENT = 3
const val CRYPTARITHM_MAX_POWER = 999L

const val CRYPTARITHM_LAYOUT_LINES = "lines"
const val CRYPTARITHM_LAYOUT_GRID = "grid"

@Serializable
data class CryptarithmPuzzleEntry(
    val id: String,
    val difficulty: String,
    val layout: String,
    val lines: List<String> = emptyList(),
    val grid: List<List<String>> = emptyList(),
    val givens: Map<String, Int> = emptyMap(),
    val solution: Map<String, Int>,
    val manyAnswers: Boolean = false,
    val challenger: Boolean = false,
    val rating: Int? = null,
)

class CryptarithmPuzzle(val equations: List<CryptarithmEquation>, val givens: Map<Char, Int>) {
    val letters: List<Char> = equations.flatMap { it.letters }.distinct().sorted()
    val leadingLetters: Set<Char> = equations.flatMap { it.words }.filter { it.length >= 2 }.map { it.first() }.toSet()
}

val CryptarithmPuzzleEntry.isGrid: Boolean get() = layout == CRYPTARITHM_LAYOUT_GRID

val CryptarithmPuzzle.isWordSum: Boolean
    get() = equations.singleOrNull()?.let { equation ->
        stackedOperands(equation)?.let { operands -> operands.size >= 2 && operands.all { it.second } } ?: false
    } ?: false

val CryptarithmPuzzleEntry.isWordSum: Boolean get() = !isGrid && lines.size == 1 && toPuzzle().isWordSum

fun CryptarithmPuzzleEntry.equations(): List<CryptarithmEquation> =
    if (isGrid) cryptarithmGridEquations(grid) else lines.map(::parseCryptarithmEquation)

fun CryptarithmPuzzleEntry.toPuzzle(): CryptarithmPuzzle =
    CryptarithmPuzzle(equations(), givens.toCharDigits())

fun Map<String, Int>.toCharDigits(): Map<Char, Int> = entries.associate { it.key.single() to it.value }

fun Map<Char, Int>.toStringDigits(): Map<String, Int> = entries.associate { it.key.toString() to it.value }
