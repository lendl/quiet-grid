package com.quietgrid.app.ui.yearreview

import kotlin.random.Random

private val DIGIT_ROWS = mapOf(
    '0' to "01110 10001 10001 10001 10001 10001 01110",
    '1' to "00100 01100 00100 00100 00100 00100 01110",
    '2' to "01110 10001 00001 00110 01000 10000 11111",
    '3' to "11110 00001 00001 01110 00001 00001 11110",
    '4' to "10010 10010 10010 11111 00010 00010 00010",
    '5' to "11111 10000 11110 00001 00001 10001 01110",
    '6' to "01110 10000 10000 11110 10001 10001 01110",
    '7' to "11111 00001 00010 00010 00100 00100 00100",
    '8' to "01110 10001 10001 01110 10001 10001 01110",
    '9' to "01110 10001 10001 01111 00001 00001 01110",
)

const val DIGIT_HEIGHT = 7
const val DIGIT_PITCH = 6

fun digitRows(digit: Char): List<String> = DIGIT_ROWS.getValue(digit).split(" ")

fun numberPicture(number: Int): List<List<Boolean>> {
    val digits = number.toString().map(::digitRows)
    return List(DIGIT_HEIGHT) { row -> digits.joinToString("0") { it[row] }.map { it == '1' } }
}

fun clueRuns(line: List<Boolean>): List<Int> {
    val runs = mutableListOf<Int>()
    var run = 0
    line.forEach { filled ->
        if (filled) {
            run++
        } else if (run > 0) {
            runs += run
            run = 0
        }
    }
    if (run > 0) runs += run
    return runs.ifEmpty { listOf(0) }
}

data class HiddenWords(val letters: List<List<Char>>, val words: List<List<Pair<Int, Int>>>)

private const val PLACE_TRIES = 400
private const val FILLER = "ABCDEFGHILMNOPRSTUVWY"
private val DIRECTIONS = listOf(0 to 1, 1 to 0, 1 to 1)

fun hideWords(names: List<String>, rows: Int, cols: Int, random: Random): HiddenWords {
    val grid = HashMap<Pair<Int, Int>, Char>()
    val words = names.map { name -> name.uppercase().filter { it.isLetterOrDigit() } }
        .filter { it.length in 2..maxOf(rows, cols) }
        .mapNotNull { word ->
            val cells = placeWord(word, grid, rows, cols, random) ?: return@mapNotNull null
            cells.forEachIndexed { i, cell -> grid[cell] = word[i] }
            cells
        }
    return HiddenWords(List(rows) { row -> List(cols) { col -> grid[row to col] ?: FILLER[random.nextInt(FILLER.length)] } }, words)
}

private fun placeWord(word: String, grid: Map<Pair<Int, Int>, Char>, rows: Int, cols: Int, random: Random): List<Pair<Int, Int>>? {
    repeat(PLACE_TRIES) {
        val (down, right) = DIRECTIONS[random.nextInt(DIRECTIONS.size)]
        val rowRoom = rows - down * (word.length - 1)
        val colRoom = cols - right * (word.length - 1)
        if (rowRoom <= 0 || colRoom <= 0) return@repeat
        val row = random.nextInt(rowRoom)
        val col = random.nextInt(colRoom)
        val cells = word.indices.map { row + down * it to col + right * it }
        if (cells.none { it in grid }) return cells
    }
    return null
}
