package com.quietgrid.engine.cryptarithm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CryptarithmExpressionTest {
    private val sampleGrid = listOf(
        listOf("C", "+", "D", "=", "F"),
        listOf("*", "", "-", "", "-"),
        listOf("H", "-", "K", "=", "L"),
        listOf("=", "", "=", "", "="),
        listOf("M", "", "N", "", "P"),
    )

    @Test
    fun `times binds tighter than plus`() {
        val equation = parseCryptarithmEquation("C + D * F = H")
        assertEquals(14L, evaluateCryptarithm(equation.left, mapOf('C' to 2, 'D' to 3, 'F' to 4)))
    }

    @Test
    fun `brackets change the order`() {
        val equation = parseCryptarithmEquation("(C + D) * F = H")
        assertEquals(20L, evaluateCryptarithm(equation.left, mapOf('C' to 2, 'D' to 3, 'F' to 4)))
    }

    @Test
    fun `format drops brackets that are not needed`() {
        assertEquals("C + D * F = H", formatCryptarithmEquation(parseCryptarithmEquation("C + (D * F) = H")))
    }

    @Test
    fun `format keeps brackets that are needed`() {
        assertEquals("C - (D - F) = H", formatCryptarithmEquation(parseCryptarithmEquation("C - (D - F) = H")))
        assertEquals("(C + D) * F = H", formatCryptarithmEquation(parseCryptarithmEquation("(C + D) * F = H")))
    }

    @Test
    fun `grid rows and columns give across then down equations`() {
        val texts = cryptarithmGridEquations(sampleGrid).map(::formatCryptarithmEquation)
        assertEquals(listOf("C + D = F", "H - K = L", "C * H = M", "D - K = N", "F - L = P"), texts)
    }

    @Test
    fun `transposing a grid swaps across and down`() {
        val texts = cryptarithmGridEquations(transposeCryptarithmGrid(sampleGrid)).map(::formatCryptarithmEquation)
        assertEquals(setOf("C + D = F", "H - K = L", "C * H = M", "D - K = N", "F - L = P"), texts.toSet())
    }

    @Test
    fun `bad text is rejected`() {
        assertFailsWith<IllegalArgumentException> { parseCryptarithmEquation("C + = D") }
    }
}
