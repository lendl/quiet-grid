package com.quietgrid.app.ui.yearreview

import org.junit.Test
import kotlin.random.Random
import kotlin.test.assertEquals

class YearBoardArtTest {

    @Test
    fun cluesAreTheLengthsOfTheFilledRuns() {
        assertEquals(listOf(2, 1), clueRuns(listOf(true, true, false, true)))
    }

    @Test
    fun anEmptyLineHasAZeroClue() {
        assertEquals(listOf(0), clueRuns(listOf(false, false)))
    }

    @Test
    fun theNumberPictureHasAnEmptyColumnBetweenDigits() {
        val picture = numberPicture(87)
        assertEquals(DIGIT_HEIGHT to 11, picture.size to picture.first().size)
        assertEquals(listOf(false), picture.map { it[5] }.distinct())
    }

    @Test
    fun hiddenWordsCanBeReadBackFromTheGrid() {
        val hidden = hideWords(listOf("Sudoku", "Block Fill"), 9, 10, Random(7))
        assertEquals(listOf("SUDOKU", "BLOCKFILL"), hidden.words.map { cells -> cells.joinToString("") { (r, c) -> hidden.letters[r][c].toString() } })
    }

    @Test
    fun aNameLongerThanTheGridIsLeftOut() {
        assertEquals(emptyList(), hideWords(listOf("Matching Pairs"), 5, 5, Random(7)).words)
    }
}
