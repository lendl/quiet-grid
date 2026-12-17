package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CryptarithmEvaluatorTest {
    private fun left(text: String) = parseCryptarithmEquation("$text = Y").left

    @Test
    fun `inexact division is invalid`() {
        assertNull(evaluateCryptarithm(left("CD / F"), mapOf('C' to 1, 'D' to 2, 'F' to 5)))
    }

    @Test
    fun `a root of a non-square is invalid`() {
        assertNull(evaluateCryptarithm(left("sqrt(CD)"), mapOf('C' to 5, 'D' to 0)))
    }

    @Test
    fun `a root of a square is its root`() {
        assertEquals(7L, evaluateCryptarithm(left("sqrt(CD)"), mapOf('C' to 4, 'D' to 9)))
    }

    @Test
    fun `a power within the cap is computed`() {
        assertEquals(8L, evaluateCryptarithm(left("C ^ D"), mapOf('C' to 2, 'D' to 3)))
        assertEquals(729L, evaluateCryptarithm(left("C ^ D"), mapOf('C' to 9, 'D' to 3)))
    }

    @Test
    fun `a power above the cap is invalid`() {
        assertNull(evaluateCryptarithm(left("C ^ D"), mapOf('C' to 2, 'D' to 4)))
    }

    @Test
    fun `a negative step is invalid`() {
        assertNull(evaluateCryptarithm(left("C - D"), mapOf('C' to 2, 'D' to 5)))
    }

    @Test
    fun `division by zero is invalid`() {
        assertNull(evaluateCryptarithm(left("C / D"), mapOf('C' to 2, 'D' to 0)))
    }
}
