package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val seeSum = linesEntry(
    "HI + I = SEE",
    solution = mapOf("H" to 9, "I" to 5, "S" to 1, "E" to 0),
)

class CryptarithmWordSumTest {
    @Test
    fun `a single stacked sum is a word sum`() {
        assertTrue(seeSum.isWordSum)
    }

    @Test
    fun `two equations are not a word sum`() {
        assertFalse(mediumExample.isWordSum)
    }

    @Test
    fun `a column check needs a carry out of the ones when the answer is longer`() {
        val state = stateOf(listOf("HI + I = SEE"), candidates = mapOf('S' to setOf(1)))
        appliedStep(CryptarithmTechnique.COLUMN_CHECK, state)
        assertEquals(setOf(5, 6, 7, 8, 9), state.candidates('I'))
    }

    @Test
    fun `hi plus i is see grades easy`() {
        val grading = gradeCryptarithm(seeSum)
        assertEquals("easy", grading.grade)
        assertTrue(grading.shapeOk)
    }

    @Test
    fun `an odd form swaps the two words above the line`() {
        assertEquals(listOf("I + HI = SEE"), cryptarithmForm(seeSum, 1).lines)
    }

    @Test
    fun `an even form keeps the word sum as it is`() {
        assertEquals(seeSum, cryptarithmForm(seeSum, 2))
    }

    @Test
    fun `a word sum replays only with its words swapped`() {
        assertEquals(1, cryptarithmReplayCandidates(seeSum).size)
    }
}
